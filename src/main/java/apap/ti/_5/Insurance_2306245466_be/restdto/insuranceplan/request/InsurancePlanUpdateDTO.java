package apap.ti._5.Insurance_2306245466_be.restdto.insuranceplan.request;

import apap.ti._5.Insurance_2306245466_be.model.ServiceEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InsurancePlanUpdateDTO {
    @NotBlank(message = "Id plan tidak boleh kosong.")
    private String Id;

    @NotBlank(message = "Nama plan asuransi tidak boleh kosong.")
    private String planName;

    @NotNull(message = "Harga tidak boleh kosong.")
    @Min(value = 1, message = "Harga Plan harus bernilai minimal 1.")
    private Integer price;

    @NotNull(message = "Coverage tidak boleh kosong.")
    @Min(value = 1, message = "Nilai coverage harus bernilai minimal 1.")
    private Integer coverage;

    @NotBlank(message = "Detail coverage tidak boleh kosong.")
    private String coverageDetails;

    @NotNull(message = "Layanan tidak boleh kosong.")
    @Size(min = 1, message = "Daftar Layanan yang Dicakup harus memiliki minimal satu item.")
    private List<ServiceEnum> applicableService;

    @NotNull(message = "Durasi Masa  Berlaku (dalam hari) tidak boleh kosong.")
    @Min(value = 1, message = "Durasi Masa Berlaku harus minimal 1 hari.")
    private Integer expiredByDays;
}
