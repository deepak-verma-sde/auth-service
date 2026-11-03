package web.minda.project.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/auth")
public class WebPageController {

	@RequestMapping("/loginpage")
	public String forwardToReact() {
		return "forward:/projectLoginpage/index.html";
	}
	
	@RequestMapping("/createAccount")
	public String forwardTocreateAccount() {
		return "forward:/projectLoginpage/index.html";
	}

	@RequestMapping(value = { "/employeeDashboard" })
	public String forwardToDashboard() {
		return "forward:/projectEmployeeDashboard/index.html";
	}
    

}
