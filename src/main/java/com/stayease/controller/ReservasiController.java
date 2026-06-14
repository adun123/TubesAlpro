package com.stayease.controller;

import com.stayease.model.Kamar;
import com.stayease.model.Reservasi;
import com.stayease.model.StatusKamar;
import com.stayease.model.StatusReservasi;
import com.stayease.model.Tamu;
import com.stayease.service.AuthService;
import com.stayease.service.DataStore;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/reservasi")
public class ReservasiController extends BaseController {
    private final DataStore dataStore;

    public ReservasiController(AuthService authService, DataStore dataStore) {
        super(authService);
        this.dataStore = dataStore;
    }

    @GetMapping
    public String list(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "success", required = false) String success,
                       Model model,
                       HttpSession session) {
        if (!addCommon(model, session)) return "redirect:/login";
        if (!can(session, "RESERVATION")) return deniedRedirect();

        List<Reservasi> daftarReservasi = new ArrayList<>(dataStore.getDaftarReservasi());
        daftarReservasi.sort(Comparator.comparing(Reservasi::getIdReservasi));

        model.addAttribute("daftarReservasi", daftarReservasi);
        model.addAttribute("daftarTamu", dataStore.getDaftarTamu());
        model.addAttribute("daftarKamar", daftarKamarTersediaUntukReservasi());

        if ("tanggal".equals(error)) {
            model.addAttribute("error", "Tanggal check-out harus lebih besar dari tanggal check-in.");
        } else if ("kamar".equals(error)) {
            model.addAttribute("error", "Kamar tidak tersedia atau sudah digunakan pada reservasi aktif.");
        } else if ("data".equals(error)) {
            model.addAttribute("error", "Data tamu atau kamar tidak ditemukan.");
        }

        if ("booking".equals(success)) {
            model.addAttribute("success", "Reservasi berhasil dibuat.");
        } else if ("batal".equals(success)) {
            model.addAttribute("success", "Reservasi berhasil dibatalkan.");
        }

        return "reservasi";
    }

    @PostMapping("/add")
    public String add(@RequestParam("idTamu") String idTamu,
                      @RequestParam("nomorKamar") String nomorKamar,
                      @RequestParam("tanggalCheckIn") String tanggalCheckIn,
                      @RequestParam("tanggalCheckOut") String tanggalCheckOut,
                      HttpSession session) {
        if (currentStaff(session) == null) return "redirect:/login";
        if (!can(session, "RESERVATION")) return deniedRedirect();

        Tamu tamu = dataStore.cariTamu(idTamu);
        Kamar kamar = dataStore.cariKamar(nomorKamar);

        if (tamu == null || kamar == null) {
            return "redirect:/reservasi?error=data";
        }

        LocalDate checkIn = LocalDate.parse(tanggalCheckIn);
        LocalDate checkOut = LocalDate.parse(tanggalCheckOut);

        if (!checkOut.isAfter(checkIn)) {
            return "redirect:/reservasi?error=tanggal";
        }

        if (kamar.getStatusKamar() != StatusKamar.TERSEDIA) {
            return "redirect:/reservasi?error=kamar";
        }

        if (kamarSedangDipakai(nomorKamar, checkIn, checkOut)) {
            return "redirect:/reservasi?error=kamar";
        }

        Reservasi reservasi = new Reservasi(
                dataStore.nextReservasiId(),
                tamu,
                kamar,
                checkIn,
                checkOut
        );

        dataStore.getHotel().tambahReservasi(reservasi);

        // ini bagian penting:
        // setelah kamar berhasil di-booking, status kamar berubah menjadi DIBOOKING
        kamar.setStatusKamar(StatusKamar.DIBOOKING);

        return "redirect:/reservasi?success=booking";
    }

    @PostMapping("/batal")
    public String cancel(@RequestParam("idReservasi") String idReservasi,
                         HttpSession session) {
        if (currentStaff(session) == null) return "redirect:/login";
        if (!can(session, "RESERVATION")) return deniedRedirect();

        Reservasi reservasi = dataStore.cariReservasi(idReservasi);

        if (reservasi != null && reservasi.getStatusReservasi() == StatusReservasi.DIBOOKING) {
            reservasi.batalkanReservasi();
        }

        return "redirect:/reservasi?success=batal";
    }

    private List<Kamar> daftarKamarTersediaUntukReservasi() {
        List<Kamar> hasil = new ArrayList<>();

        for (Kamar kamar : dataStore.getDaftarKamar()) {
            boolean statusTersedia = kamar.getStatusKamar() == StatusKamar.TERSEDIA;
            boolean tidakAdaReservasiAktif = !kamarPunyaReservasiAktif(kamar.getNomorKamar());

            if (statusTersedia && tidakAdaReservasiAktif) {
                hasil.add(kamar);
            }
        }

        hasil.sort(Comparator.comparingInt(k -> angkaNomorKamar(k.getNomorKamar())));

        return hasil;
    }

    private boolean kamarPunyaReservasiAktif(String nomorKamar) {
        return dataStore.getDaftarReservasi().stream()
                .anyMatch(r ->
                        r.getKamar().getNomorKamar().equalsIgnoreCase(nomorKamar)
                                && reservasiAktif(r)
                );
    }

    private boolean kamarSedangDipakai(String nomorKamar,
                                       LocalDate checkInBaru,
                                       LocalDate checkOutBaru) {
        return dataStore.getDaftarReservasi().stream()
                .anyMatch(r ->
                        r.getKamar().getNomorKamar().equalsIgnoreCase(nomorKamar)
                                && reservasiAktif(r)
                                && tanggalBentrok(
                                        checkInBaru,
                                        checkOutBaru,
                                        r.getTanggalCheckIn(),
                                        r.getTanggalCheckOut()
                                )
                );
    }

    private boolean reservasiAktif(Reservasi reservasi) {
        return reservasi.getStatusReservasi() == StatusReservasi.DIBOOKING
                || reservasi.getStatusReservasi() == StatusReservasi.CHECK_IN;
    }

    private boolean tanggalBentrok(LocalDate mulaiBaru,
                                   LocalDate selesaiBaru,
                                   LocalDate mulaiLama,
                                   LocalDate selesaiLama) {
        return mulaiBaru.isBefore(selesaiLama) && selesaiBaru.isAfter(mulaiLama);
    }

    private int angkaNomorKamar(String nomorKamar) {
        try {
            return Integer.parseInt(nomorKamar.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }
}