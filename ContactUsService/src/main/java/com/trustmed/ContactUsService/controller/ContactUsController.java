package com.trustmed.ContactUsService.controller;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.trustmed.ContactUsService.apiResponse.ApiResponse;
import com.trustmed.ContactUsService.entity.ContactUs;
import com.trustmed.ContactUsService.exception.BadRequestException;
import com.trustmed.ContactUsService.exception.NotFoundException;
import com.trustmed.ContactUsService.services.ContactUsService;

import lombok.AllArgsConstructor;

@CrossOrigin(origins = "http://localhost:5173")
@Controller
@AllArgsConstructor
@RequestMapping("/contact")
public class ContactUsController {
	
	@Autowired
	private ContactUsService contactUsService;
	
	private static final Logger logger = LoggerFactory.getLogger(ContactUsController.class);
	
	@PostMapping("/save")
	public ResponseEntity<ApiResponse<ContactUs>> saveContactUs(@RequestBody ContactUs contact){
		logger.info("======================================*******************======================================");
		logger.info("======================================*******************======================================");
//		ApiResponse<String> response=new ApiResponse<>();
//		response.setTimestamp(Instant.now());
		logger.info("Creating contact: {}", contact);
		/*
		 * try { contactUsService.saveUser(contact);
		 * logger.info("After saveing of contactUs");
		 * response.setStatusCode(HttpStatus.CREATED.value());
		 * response.setMessage("Insurance Claim added successfully!");
		 * response.setData(contact.getId()); return
		 * ResponseEntity.status(HttpStatus.CREATED).body(response); } catch(Exception
		 * e) { logger.error("Error occurred: {}", e.getMessage(), e);
		 * response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		 * response.setMessage("e.getMessage"); return
		 * ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response); }
		 *	}
		 */
		try {
			ContactUs created = contactUsService.saveContact(contact);
			logger.info("New contact created successfully! ");
			return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(
					HttpStatus.CREATED.value(), "Contact created successfully", Instant.now(), created));
		} catch (BadRequestException e) {
			logger.error("Unable to contact {}", e.getMessage());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(
				HttpStatus.BAD_REQUEST.value(), e.getMessage(), Instant.now(), null));
		}
	}
	
	@GetMapping("/getAll")
	public ResponseEntity<ApiResponse<List<ContactUs>>> getAllContact(){
		logger.info("fetching all contact");
		List<ContactUs> result=contactUsService.getAllContactRecords();
		logger.info("Contact list fetched successfully! ");
		return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "Contacts list fetched successfully", Instant.now(), result));
	}

	/*
	 * @GetMapping("/get/{id}") public ResponseEntity<Optional<ContactUs>>
	 * getById(@PathVariable String id){ Optional<ContactUs>
	 * result=contactUsService.getContacteDetailsById(id); if(result.isPresent()) {
	 * return ResponseEntity.ok(result); } return ResponseEntity.notFound().build();
	 * }
	 */
	
	@GetMapping("/get/{id}")
	public ResponseEntity<ApiResponse<ContactUs>> getUserByUsername(@PathVariable String id) {
	Optional<ContactUs> contact = contactUsService.getContacteDetailsById(id);
	return contact.map(value ->{
		logger.info("Contact found with id: {}", id);
		return ResponseEntity.ok(new ApiResponse<>(200, "Contact found", Instant.now(), value));
		}).orElseThrow(() -> {
			logger.info("Contact not found with id: {}: {}", id);
			return new NotFoundException("Contact not found with id: " + id);
		});
	}

	
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<ApiResponse<?>> delete(@PathVariable String id){
//		Optional<ContactUs> result=contactUsService.getContacteDetailsById(id);
//		if(result.isPresent()) {
//			contactUsService.deleteContact(id);
//			return ResponseEntity.ok("Deleted Contact:"+id);
//		}
//		return ResponseEntity.ofNullable("No contact details found of given Contact id:"+id);
		try {
			logger.info("finding Contact to delete with given id{}", id);
			contactUsService.deleteContact(id);
			logger.info("Contact deleted for given id{}",id);
			return ResponseEntity.ok(new ApiResponse<>(200, "Contact deleted for given id", Instant.now(), null));
		}
		catch(NotFoundException e) {
			logger.error("Contact not found to delete ",e.getMessage());
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
					new ApiResponse<>(200, "Contact not founs to delete for given id", Instant.now(), null));			
		}catch (Exception e) {
			logger.error("Unexpected error occure during delete",e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
					new ApiResponse<>(200, "Unexpected error occure during delete", Instant.now(), null));			
		}
		
	}	
}