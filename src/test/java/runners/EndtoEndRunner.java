package runners;

import org.junit.AfterClass;
import org.junit.runner.RunWith;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
//import utils.EmailReportSender;
import utils.ReportUtils;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
    		"src/test/resources/features/application.feature",
//    		"src/test/resources/features/applicationpermission.feature",
//    		"src/test/resources/features/version.feature",
//    		"src/test/resources/features/applicationrepeaters.feature",
//    		"src/test/resources/features/datasourcepropertyvalues.feature",
//    		"src/test/resources/features/formcollaborators.feature",
//    		"src/test/resources/features/formguidance.feature",
//    		"src/test/resources/features/formhistoricalvalue.feature",
//    		"src/test/resources/features/formuserdetails.feature",
//    		"src/test/resources/features/formvalue.feature",
//    		"src/test/resources/features/formulavalue.feature",
//    		"src/test/resources/features/nodepropertyvalue.feature",
//    		"src/test/resources/features/notification.feature",
//    		"src/test/resources/features/session.feature",
//    		"src/test/resources/features/socialshareinvite.feature",
//    		"src/test/resources/features/solutiondomainentityIdreference.feature",
//    		"src/test/resources/features/tapaction.feature",
//    		"src/test/resources/features/workflowInvites.feature",
    		},
    glue = {"form_persistence"},
    plugin = {"pretty", "reports.ExtentCucumberListener"},
    monochrome = true
)
public class EndtoEndRunner {
//	@AfterClass
//	public static void tearDown() {
//	    try {
//	        // You can change extension to .html or .pdf depending on your report
//	        String latest = ReportUtils.getLatestReportFile("target", ".html");
//	        System.out.println("Latest report file: " + latest);
//
//	        if (latest != null) {
//	            // change recipient(s) as needed (comma-separated accepted by InternetAddress.parse)
//	            EmailReportSender.sendReport("chetan.patil@dharbor.com", latest);
//	        } else {
//	            System.out.println("No report file found in target/ to send.");
//	        }
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	    }
//	}
	
//	@AfterClass
//	public static void tearDown() {
//	    try {
//	        // Optional: ask your Extent listener to flush if available so HTML is finalized
//	        try {
//	            // if you implemented a flush method on your listener/manager, call it:
//	            // reports.ExtentCucumberListener.flushReports();
//	        } catch (Throwable ignored) {}
//
//	        // Print the resolved latest file (debug)
//	        String latest = ReportUtils.getLatestReportFile("target", ".html");
//	        System.out.println("Latest report file : " + latest);
//
//	        // Read version stored earlier by VersionSteps
//	        String version = System.getProperty("detected.version", "").trim();
//
//	        // Call EmailReportSender which will find the latest HTML and include version in subject/body
//	        EmailReportSender.sendReport("chetan.patil@dharbor.com", version);
//
//	        System.out.println("Email triggered with version=" + version);
//
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	    }
//	}
	
}