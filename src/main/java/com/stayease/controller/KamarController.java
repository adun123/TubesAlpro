package com.stayease.controller;

import com.stayease.model.Kamar;
import com.stayease.model.KamarStandard;
import com.stayease.model.KamarVIP;
import com.stayease.model.StatusKamar;
import com.stayease.service.AuthService;
import com.stayease.service.DataStore;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/kamar")
public class KamarController extends BaseController {
    private final DataStore dataStore;

    public KamarController(AuthService authService, DataStore dataStore) {
        super(authService);
        this.dataStore = dataStore;
    }

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q,
                       @RequestParam(value = "duplicate", required = false) String duplicate,
                       @RequestParam(value = "deleted", required = false) String deleted,
                       @RequestParam(value = "updated", required = false) String updated,
                       Model model,
                       HttpSession session) {

        if (!addCommon(model, session)) {
            return "redirect:/login";
        }

        if (!can(session, "ROOM_VIEW")) {
            return deniedRedirect();
        }

        List<Kamar> daftarKamar = new ArrayList<>(dataStore.getDaftarKamar());

        daftarKamar.sort(Comparator.comparingInt(k -> angkaNomorKamar(k.getNomorKamar())));

        if (q != null && !q.isBlank()) {
            String keyword = q.trim().toLowerCase();

            daftarKamar = daftarKamar.stream()
                    .filter(k -> k.getNomorKamar().toLowerCase().contains(keyword))
                    .toList();
        }

        model.addAttribute("daftarKamar", daftarKamar);
        model.addAttribute("statuses", StatusKamar.values());
        model.addAttribute("q", q);

        if (duplicate != null) {
            model.addAttribute("error", "Nomor kamar sudah ada. Gunakan nomor kamar lain.");
        }

        if (deleted != null) {
            model.addAttribute("success", "Kamar berhasil dihapus.");
        }

        if (updated != null) {
            model.addAttribute("success", "Status kamar berhasil diperbarui.");
        }

        return "kamar";
    }

    @PostMapping("/add")
    public String add(@RequestParam("nomorKamar") String nomorKamarInput,
                      @RequestParam("tipeKamar") String tipeKamar,
                      @RequestParam("hargaKamar") double hargaKamar,
                      @RequestParam(value = "biayaTambahan", defaultValue = "0") double biayaTambahan,
                      HttpSession session) {

        if (currentStaff(session) == null) {
            return "redirect:/login";
        }

        if (!can(session, "ROOM_MANAGE")) {
            return deniedRedirect();
        }

        String nomorKamarBaru = nomorKamarInput.trim();

        boolean nomorSudahAda = dataStore.getDaftarKamar().stream()
                .anyMatch(k -> k.getNomorKamar().equalsIgnoreCase(nomorKamarBaru));

        if (nomorSudahAda) {
            return "redirect:/kamar?duplicate=1";
        }

        Kamar kamar;

        if (tipeKamar.equalsIgnoreCase("VIP")) {
            kamar = new KamarVIP(
                    nomorKamarBaru,
                    hargaKamar,
                    StatusKamar.TERSEDIA,
                    biayaTambahan
            );
        } else {
            kamar = new KamarStandard(
                    nomorKamarBaru,
                    hargaKamar,
                    StatusKamar.TERSEDIA
            );
        }

        dataStore.getHotel().tambahKamar(kamar);

        return "redirect:/kamar";
    }

    @PostMapping("/status")
    public String updateStatus(@RequestParam("nomorKamar") String nomorKamar,
                               @RequestParam("statusKamar") StatusKamar statusKamar,
                               HttpSession session) {

        if (currentStaff(session) == null) {
            return "redirect:/login";
        }

        if (!canAny(session, "ROOM_MANAGE", "HOUSEKEEPING_UPDATE")) {
            return deniedRedirect();
        }

        Kamar kamar = dataStore.cariKamar(nomorKamar);

        if (kamar != null) {
            kamar.setStatusKamar(statusKamar);
        }

        return "redirect:/kamar?updated=1";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("nomorKamar") String nomorKamar,
                         HttpSession session) {

        if (currentStaff(session) == null) {
            return "redirect:/login";
        }

        if (!can(session, "ROOM_MANAGE")) {
            return deniedRedirect();
        }

        dataStore.getDaftarKamar()
                .removeIf(k -> k.getNomorKamar().equalsIgnoreCase(nomorKamar));

        return "redirect:/kamar?deleted=1";
    }

    private int angkaNomorKamar(String nomorKamar) {
        try {
            return Integer.parseInt(nomorKamar.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }
}