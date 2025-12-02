package apap.ti._5.Insurance_2306245466_be.restcontroller;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import apap.ti._5.Insurance_2306245466_be.restdto.bill.request.BillCallbackDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.request.CreatePolicyDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.Insurance_2306245466_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.policy.response.PolicyResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.PolicyRestService;

@RestController
@RequestMapping("/api/policies")
public class PolicyRestController {
    @Autowired
    private PolicyRestService policyRestService;

    // Mengambil daftar seluruh polis asuransi, dapat difilter menggunakan kata kunci pencarian.
    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<PolicyResponseDTO>>>  getAllPolicies(@RequestParam (required = false) String search) {
        var baseResponseDTO = new BaseResponseDTO<List<PolicyResponseDTO>>();

        List<PolicyResponseDTO> policies = policyRestService.getAllPolicy(search);
        baseResponseDTO.setData(policies);
        baseResponseDTO.setMessage("Data policy berhasil ditemukan");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Mengambil detail lengkap polis asuransi berdasarkan ID polis.
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<PolicyResponseDTO>> getPolicyById(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<PolicyResponseDTO>();
        PolicyResponseDTO policy = policyRestService.getPolicyById(id);
        if(policy == null){
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Policy dengan ID " + id + " tidak ditemukan");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setData(policy);
        baseResponseDTO.setMessage("Policy berhasil ditemukan");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Membuat polis asuransi baru berdasarkan data booking dan rencana asuransi yang dipilih.
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<PolicyResponseDTO>> createPolicy(@Valid @RequestBody CreatePolicyDTO createPolicyDTO, BindingResult result) {
        var baseResponseDTO = new BaseResponseDTO<PolicyResponseDTO>();

        if(result.hasErrors()){
            String errorMessages = result.getFieldErrors().stream().map(e -> e.getDefaultMessage()).collect(Collectors.joining(", "));
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages);
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        PolicyResponseDTO createdPolicy = policyRestService.createPolicy(createPolicyDTO);
        if(createdPolicy == null){
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Gagal membuat policy");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        baseResponseDTO.setData(createdPolicy);
        baseResponseDTO.setMessage("Policy berhasil dibuat");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Menangani callback status pembayaran (Paid/Failed) dari sistem tagihan eksternal untuk memperbarui status polis.
    @PostMapping("/callback")
    public ResponseEntity<BaseResponseDTO<Boolean>> handlePaymentCallback(@RequestBody BillCallbackDTO callbackDTO) {
        var baseResponseDTO = new BaseResponseDTO<Boolean>();

        boolean result = policyRestService.updatePolicyStatusFromCallback(
                callbackDTO.getBillId(),
                callbackDTO.getStatus(),
                callbackDTO.getExternalId()
        );

        if (!result) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Policy tidak ditemukan atau status tidak valid");
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setData(true);
        baseResponseDTO.setMessage("Callback processed successfully");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

//    @GetMapping("/pay/{policyId}")
//    public ResponseEntity<BaseResponseDTO<String>> getPaymentUrl(@PathVariable String policyId) {
//        var baseResponseDTO = new BaseResponseDTO<String>();
//
//        try {
//            String paymentUrl = policyRestService.payPolicy(policyId);
//
//            baseResponseDTO.setStatus(HttpStatus.OK.value());
//            baseResponseDTO.setMessage("Link pembayaran valid.");
//            baseResponseDTO.setTimestamp(new Date());
//            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
//
//        } catch (IllegalArgumentException e) {
//            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
//            baseResponseDTO.setMessage(e.getMessage());
//            baseResponseDTO.setTimestamp(new Date());
//            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
//
//        } catch (IllegalStateException e) {
//            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
//            baseResponseDTO.setMessage(e.getMessage());
//            baseResponseDTO.setTimestamp(new Date());
//            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
//        }
//    }
}