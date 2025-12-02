package apap.ti._5.Insurance_2306245466_be.restcontroller;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request.InsurancePlanCreateDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request.InsurancePlanUpdateDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.Insurance_2306245466_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.response.InsurancePlanResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.InsurancePlanRestService;

@RestController
@RequestMapping("/api/insuranceplans")
public class InsurancePlanRestController {
    @Autowired
    private InsurancePlanRestService insurancePlanRestService;

    // Mengambil daftar semua rencana asuransi (insurance plans) yang tersedia, opsional dengan filter pencarian.
    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<InsurancePlanResponseDTO>>>  getAllInsurancePlans(@RequestParam(required = false) String search) {
        var baseResponseDTO = new BaseResponseDTO<List<InsurancePlanResponseDTO>>();

        List<InsurancePlanResponseDTO> insurancePlans = insurancePlanRestService.getAllInsurancePlan(search);
        baseResponseDTO.setData(insurancePlans);
        baseResponseDTO.setMessage("Data insurance plan berhasil ditemukan");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Mengambil detail informasi rencana asuransi berdasarkan ID plan.
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<InsurancePlanResponseDTO>> getInsurancePlanById(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<InsurancePlanResponseDTO>();

        InsurancePlanResponseDTO insurancePlan = insurancePlanRestService.getInsurancePlanById(id);

        if(insurancePlan == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Insurance plan tidak ditemukan");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setData(insurancePlan);
        baseResponseDTO.setMessage("Data insurance plan berhasil ditemukan");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Membuat data rencana asuransi baru ke dalam sistem.
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<InsurancePlanResponseDTO>> createInsurancePlan(@Valid @RequestBody InsurancePlanCreateDTO insurancePlanCreateDTO, BindingResult result){
        var baseResponseDTO = new BaseResponseDTO<InsurancePlanResponseDTO>();
        if(result.hasErrors()){
            String errorMessages = result.getFieldErrors().stream().map(e -> e.getDefaultMessage()).collect(Collectors.joining(", "));
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages);
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        InsurancePlanResponseDTO createdInsurancePlan = insurancePlanRestService.createInsurancePlan(insurancePlanCreateDTO);

        if(createdInsurancePlan == null){
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Gagal membuat Insurance Plan");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setData(createdInsurancePlan);
        baseResponseDTO.setMessage("Insurance Plan berhasil dibuat");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Memperbarui informasi pada rencana asuransi yang sudah ada.
    @PutMapping("/update")
    public ResponseEntity<BaseResponseDTO<InsurancePlanResponseDTO>> updateInsurancePlan(@Valid @RequestBody InsurancePlanUpdateDTO insurancePlanUpdateDTO, BindingResult result){
        var baseResponseDTO = new BaseResponseDTO<InsurancePlanResponseDTO>();
        if(result.hasErrors()){
            String errorMessages = result.getFieldErrors().stream().map(e -> e.getDefaultMessage()).collect(Collectors.joining(", "));
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages);
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        InsurancePlanResponseDTO updatedInsurancePlan = insurancePlanRestService.updateInsurancePlan(insurancePlanUpdateDTO);

        if(updatedInsurancePlan == null){
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Gagal memperbarui Insurance Plan");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setData(updatedInsurancePlan);
        baseResponseDTO.setMessage("Insurance Plan berhasil diperbarui");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Melakukan penghapusan (soft delete) pada rencana asuransi berdasarkan ID.
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<BaseResponseDTO<Boolean>> deleteInsurancePlan(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<Boolean>();
        Boolean isDeleted = insurancePlanRestService.deleteInsurancePlan(id);
        if (isDeleted == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Gagal menghapus Insurance Plan");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        } else if (!isDeleted) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Insurance Plan tidak dapat dihapus sebab memiliki ordered plans yang masih aktif");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        baseResponseDTO.setData(true);
        baseResponseDTO.setMessage("Insurance Plan berhasil dihapus");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
}
