package com.skywins.Job.Application.company;

import com.skywins.Job.Application.common.ApiResponse;
import com.skywins.Job.Application.company.dto.CompanyResponse;
import com.skywins.Job.Application.user.User;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {
  private CompanyService companyService;

  public CompanyController(CompanyService companyService) {
    this.companyService = companyService;
  }

  @GetMapping
  public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAllCompanies() {
    List<CompanyResponse> companies =
        companyService.getAllCompanies().stream().map(CompanyResponse::from).toList();
    return new ResponseEntity<>(ApiResponse.of(companies, companies.size()), HttpStatus.OK);
  }

  @GetMapping("/{id}")
  public ResponseEntity<CompanyResponse> getCompany(@PathVariable Long id) {
    Company company = companyService.getCompanyById(id);
    if (company != null) {
      return new ResponseEntity<>(CompanyResponse.from(company), HttpStatus.OK);
    } else {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping
  public Company createCompany(@RequestAttribute User account, @RequestBody Company data) {
    return companyService.createCompany(account, data);
  }

  @PutMapping("/{id}")
  public void updateCompany(
      @RequestAttribute User account, @PathVariable Long id, @RequestBody Company data) {
    companyService.updateCompany(account, id, data);
  }

  @DeleteMapping("/{id}")
  public void deleteCompanyById(@RequestAttribute User account, @PathVariable Long id) {
    companyService.deleteCompanyById(account, id);
  }

  @PutMapping("/{id}/owner/{userId}")
  public void assignOwner(
      @RequestAttribute User account, @PathVariable Long id, @PathVariable Long userId) {
    companyService.assignOwner(account, id, userId);
  }
}
