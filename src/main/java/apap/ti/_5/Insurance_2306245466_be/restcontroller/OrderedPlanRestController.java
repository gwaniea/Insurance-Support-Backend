package apap.ti._5.Insurance_2306245466_be.restcontroller;

import apap.ti._5.Insurance_2306245466_be.restdto.BaseResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.orderedplan.response.OrderedPlanResponseDTO;
import apap.ti._5.Insurance_2306245466_be.restservice.OrderedPlanRestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/orderedplans")
public class OrderedPlanRestController {
    @Autowired
    private OrderedPlanRestService orderedPlanRestService;

    // Mengambil daftar rencana yang telah dipesan (ordered plans) yang terhubung dengan ID polis tertentu.
    @GetMapping("")
    public ResponseEntity<BaseResponseDTO<List<OrderedPlanResponseDTO>>> getOrderedPlanByPolicyId(@RequestParam (required = true) String policyId) {
        var baseResponseDTO = new BaseResponseDTO<List<OrderedPlanResponseDTO>>();

        List<OrderedPlanResponseDTO> orderedPlan = orderedPlanRestService.getOrderedPlansByPolicyId(policyId);

        if (orderedPlan == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Ordered Plan Tidak Ditemukan");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(orderedPlan);
        baseResponseDTO.setMessage("Ordered Plan Berhasil Ditemukan");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    // Mengambil detail spesifik dari sebuah ordered plan berdasarkan ID-nya.
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<OrderedPlanResponseDTO>> getOrderedPlanById(@PathVariable String id) {
        var baseResponseDTO = new BaseResponseDTO<OrderedPlanResponseDTO>();

        OrderedPlanResponseDTO orderedPlan = orderedPlanRestService.getOrderedPlanById(id);

        if (orderedPlan == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Ordered Plan Tidak Ditemukan");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(orderedPlan);
        baseResponseDTO.setMessage("Ordered Plan Berhasil Ditemukan");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

}
