package apap.ti._5.Insurance_2306245466_be.restcontroller;

import java.util.Date;
import java.util.List;

import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimAcceptDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.ClaimRejectDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.request.CreateClaimDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.Insurance_2306245466_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.claim.response.ClaimResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.ClaimRestService;


@RestController
@RequestMapping("/api/claims")
public class ClaimRestController {
    @Autowired
    private ClaimRestService claimRestService;

    //Mengambil daftar seluruh klaim dengan opsi filter berdasarkan kata kunci pencarian, status, dan ID rencana asuransi.
    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<ClaimResponseDTO>>> getAllClaims(@RequestParam (required = false) String search,
                                                                                @RequestParam (required = false) String status,
                                                                                @RequestParam (required = false) String insurancePlanId) {
        var baseResponseDTO = new BaseResponseDTO<List<ClaimResponseDTO>>();

        List<ClaimResponseDTO> claims = claimRestService.getAllClaims(search, status, insurancePlanId);
        baseResponseDTO.setData(claims);
        baseResponseDTO.setMessage("Data claim berhasil ditemukan");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Mengambil daftar klaim milik customer tertentu berdasarkan ID ordered plan yang terkait.
    @GetMapping("/customer/{orderedPlanId}")
    public ResponseEntity<BaseResponseDTO<List<ClaimResponseDTO>>> getAllCustClaims(@PathVariable String orderedPlanId) {
        var baseResponseDTO = new BaseResponseDTO<List<ClaimResponseDTO>>();

        List<ClaimResponseDTO> claims = claimRestService.getAllCustClaims(orderedPlanId);
        baseResponseDTO.setData(claims);
        baseResponseDTO.setMessage("Data claim berhasil ditemukan");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Mengambil detail data klaim spesifik berdasarkan ID klaim.
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<ClaimResponseDTO>> getClaimById(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<ClaimResponseDTO>();

        ClaimResponseDTO claim = claimRestService.getClaimById(id);
        if(claim == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Claim tidak dapat ditemukan");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setData(claim);
        baseResponseDTO.setMessage("Data claim berhasil ditemukan");
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Memproses penolakan pengajuan klaim dan memperbarui alasan penolakannya.
    @PutMapping("/reject")
    public ResponseEntity<BaseResponseDTO<ClaimResponseDTO>> rejectClaim(@Valid @RequestBody ClaimRejectDTO claimRejectDTO, BindingResult result){
        var baseResponseDTO = new BaseResponseDTO<ClaimResponseDTO>();
        if(result.hasErrors()){
            String errorMessages = result.getFieldErrors().stream().map(e -> e.getDefaultMessage()).collect(java.util.stream.Collectors.joining(", "));
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages);
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        Boolean isProcessed = claimRestService.processClaim(null, claimRejectDTO);
        if(!isProcessed){
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Gagal memproses penolakan claim");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Berhasil menolak claim");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }


    // Memproses penerimaan (approval) pengajuan klaim beserta catatan penerimaannya.
    @PutMapping("/accept")
    public ResponseEntity<BaseResponseDTO<ClaimResponseDTO>> acceptClaim(@Valid @RequestBody ClaimAcceptDTO claimAcceptDTO, BindingResult result){
        var baseResponseDTO = new BaseResponseDTO<ClaimResponseDTO>();
        if(result.hasErrors()){
            String errorMessages = result.getFieldErrors().stream().map(e -> e.getDefaultMessage()).collect(java.util.stream.Collectors.joining(", "));
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages);
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }
        Boolean isProcessed = claimRestService.processClaim(claimAcceptDTO, null);
        if(!isProcessed){
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Gagal memproses penerimaan claim");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Berhasil menerima claim");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Membuat pengajuan klaim baru untuk sebuah ordered plan.
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<ClaimResponseDTO>> createClaim(@Valid @RequestBody CreateClaimDTO createClaimDTO, BindingResult result) {
        var baseResponseDTO = new BaseResponseDTO<ClaimResponseDTO>();

        if (result.hasErrors()) {
            String errorMessages = result.getFieldErrors().stream()
                    .map(e -> e.getDefaultMessage())
                    .collect(java.util.stream.Collectors.joining(", "));
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages);
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        ClaimResponseDTO claim = claimRestService.createClaim(createClaimDTO);
        if (claim == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Claim Gagal Dibuat");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        baseResponseDTO.setData(claim);
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Data Claim Berhasil Dibuat");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

}
