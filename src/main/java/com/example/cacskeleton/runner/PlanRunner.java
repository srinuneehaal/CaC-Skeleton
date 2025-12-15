package com.example.cacskeleton.runner;

import com.example.cacskeleton.model.MasterPlan;
import com.example.cacskeleton.service.ChangedFilesProvider;
import com.example.cacskeleton.service.PlanApplyService;
import com.example.cacskeleton.service.PlanService;
import com.example.cacskeleton.service.plan.PlanHtmlWriter;
import com.example.cacskeleton.service.plan.PlanWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;

@Component
public class PlanRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PlanRunner.class);

    private final ChangedFilesProvider changedFilesProvider;
    private final PlanService planService;
    private final PlanWriter planWriter;
    private final PlanHtmlWriter planHtmlWriter;
    private final PlanApplyService planApplyService;

    public PlanRunner(ChangedFilesProvider changedFilesProvider,
                      PlanService planService,
                      PlanWriter planWriter,
                      PlanHtmlWriter planHtmlWriter,
                      PlanApplyService planApplyService) {
        this.changedFilesProvider = changedFilesProvider;
        this.planService = planService;
        this.planWriter = planWriter;
        this.planHtmlWriter = planHtmlWriter;
        this.planApplyService = planApplyService;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean planRequested = args.containsOption("plan");
        boolean applyRequested = args.containsOption("apply");
        if (!planRequested && !applyRequested) {
            planRequested = true;
        }

        if (planRequested) {
            List<Path> changedFiles = changedFilesProvider.loadChangedFiles();
            log.info("Discovered {} changed file(s)", changedFiles.size());
            MasterPlan plan = planService.buildPlan(changedFiles);
            planWriter.write(plan);
            planHtmlWriter.write(plan);
        }

        if (applyRequested) {
            planApplyService.applyPlan();
        }
    }
}
