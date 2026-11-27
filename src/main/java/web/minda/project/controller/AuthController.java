package web.minda.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletResponse;
import web.minda.project.entity.JwtRequest;
import web.minda.project.entity.JwtResponse;
import web.minda.project.entity.LoginMaster;
import web.minda.project.repositories.LoginMasterRepository;
import web.minda.project.repositories.RoleAuthorityMasterRepository;
import web.minda.project.security.CustomeUserDetailService;
import web.minda.project.security.JwtHelper;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {
	
    private AtomicInteger requestCount =
            new AtomicInteger(0);

	@Autowired
	private CustomeUserDetailService userDetailsService;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtHelper jwtHelper;

	@Autowired
	RoleAuthorityMasterRepository roleAuthorityMasterRepository;

	@Autowired
	LoginMasterRepository loginMasterRepositoryObject;
	LoginMaster loginMasterObject = new LoginMaster();

	@PostMapping("/login")
	public ResponseEntity<Object> login(@RequestBody JwtRequest request, HttpServletResponse servletResponse) {

		try {
//			System.out.println("running");
			authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
		} catch (BadCredentialsException ex) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Username or Password  !!");
		}

		// Load user details
		UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());

		// Generate JWT
		String token = this.jwtHelper.generateToken(userDetails);

		// Fetch additional user info
//		request.setRole(this.loginMasterRepositoryObject.getRoleById(request.getEmployeeId()));
//		request.setDepartment(this.loginMasterRepositoryObject.getDepartmentById(request.getEmployeeId()));
//		request.setName(this.loginMasterRepositoryObject.getEmployeeName(request.getEmployeeId()));

		// 🔹 Create secure HttpOnly cookie
		ResponseCookie jwtCookie = ResponseCookie.from("JWT_TOKEN", token).httpOnly(true) // cannot be accessed by JS
				.secure(true) // only sent via HTTPS
				.sameSite("Strict") // prevents CSRF attacks
				.path("/") // cookie available to entire app
				.maxAge(60 * 60) // 1 hour
				.build();

		// Add cookie to response
		servletResponse.addHeader(HttpHeaders.SET_COOKIE, jwtCookie.toString());

		// Also return response body (optional, can be removed if frontend doesn’t need
		// it)
		JwtResponse response = JwtResponse.builder().JwtToken(token) // you can remove this later if you don’t want body
																		// token
				.Username(userDetails.getUsername()).Role(request.getRole()).Department(request.getDepartment())
				.Name(request.getName()).build();

		return ResponseEntity.ok(response);
	}

	@PostMapping("/logout")
	public ResponseEntity<?> logout(HttpServletResponse response) {
		// Clear the cookie by setting same name, empty value, and maxAge=0
		ResponseCookie clearCookie = ResponseCookie.from("JWT_TOKEN", "").httpOnly(true).secure(true) // set false if
				// not using
				// HTTPS locally

				.path("/").maxAge(0) // expires immediately
				.sameSite("Strict").build();

		System.out.println("logout");
		response.setHeader(HttpHeaders.SET_COOKIE, clearCookie.toString());

		return ResponseEntity.ok("Logged out successfully");
	}
	
	
    @GetMapping("/exampleApi")
    public String testApi() {

        requestCount.incrementAndGet();

        return "Appi Execute successfully";
    }
    
    @GetMapping("/debug/request-count")
    public long getRequestCount() {

        return requestCount.get();
    }

	private void doAuthenticate(String employeeId, String password) {
		// TODO Auto-generated method stub
		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(employeeId,
				password);
		try {
			authenticationManager.authenticate(authentication);
		} catch (BadCredentialsException e) {
			throw new BadCredentialsException("Invalid Username or Password  !!");
		}
	}

}
