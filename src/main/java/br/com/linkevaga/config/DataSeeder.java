package br.com.linkevaga.config;

import br.com.linkevaga.domain.entity.*;
import br.com.linkevaga.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProfessionalRepository professionalRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final WorkingHourRepository workingHourRepository;

    public DataSeeder(
        ProfessionalRepository professionalRepository,
        ServiceItemRepository serviceItemRepository,
        WorkingHourRepository workingHourRepository
    ) {
        this.professionalRepository = professionalRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.workingHourRepository = workingHourRepository;
    }

    @Override
    public void run(String... args) {
        if (professionalRepository.count() > 0) {
            return;
        }

        Professional ana = new Professional();
        ana.setName("Ana Clara Silva");
        ana.setSlug("studio-da-ana");
        ana.setRoleTitle("Nail Designer & Lash Artist");
        ana.setBio("Especialista em alongamento em fibra de vidro, esmaltação em gel e design de olhar.");
        ana.setPhone("21999990000");
        ana.setEmail("ana@linkevaga.com.br");
        ana.setPasswordHash("demo-hash");
        ana = professionalRepository.save(ana);

        ServiceItem s1 = new ServiceItem();
        s1.setProfessional(ana);
        s1.setName("Esmaltação em Gel");
        s1.setDescription("Cutilagem combinada + esmaltação em gel de alta durabilidade.");
        s1.setDurationMinutes(60);
        s1.setPriceCents(7500);

        ServiceItem s2 = new ServiceItem();
        s2.setProfessional(ana);
        s2.setName("Alongamento Fibra de Vidro");
        s2.setDescription("Aplicação completa com curvatura natural e acabamento fino.");
        s2.setDurationMinutes(120);
        s2.setPriceCents(16000);

        ServiceItem s3 = new ServiceItem();
        s3.setProfessional(ana);
        s3.setName("Manutenção de Fibra");
        s3.setDescription("Manutenção indicada a cada 20-25 dias com troca de formato opcional.");
        s3.setDurationMinutes(90);
        s3.setPriceCents(11000);

        serviceItemRepository.saveAll(List.of(s1, s2, s3));

        for (short day = 1; day <= 5; day++) {
            WorkingHour wh = new WorkingHour();
            wh.setProfessional(ana);
            wh.setDayOfWeek(day);
            wh.setStartTime(LocalTime.of(9, 0));
            wh.setEndTime(LocalTime.of(18, 0));
            wh.setBreakStart(LocalTime.of(12, 0));
            wh.setBreakEnd(LocalTime.of(13, 0));
            wh.setActive(true);
            workingHourRepository.save(wh);
        }

        WorkingHour sat = new WorkingHour();
        sat.setProfessional(ana);
        sat.setDayOfWeek((short) 6);
        sat.setStartTime(LocalTime.of(9, 0));
        sat.setEndTime(LocalTime.of(14, 0));
        sat.setActive(true);
        workingHourRepository.save(sat);

        System.out.println(">>> Seed LinkeVaga concluído: /api/v1/public/studio-da-ana pronto para testes!");
    }
}
