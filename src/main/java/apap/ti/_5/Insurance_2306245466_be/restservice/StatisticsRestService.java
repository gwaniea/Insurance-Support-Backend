package apap.ti._5.Insurance_2306245466_be.restservice;

import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.DashboardStatisticsDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.DataPointDTO;
import apap.ti._5.Insurance_2306245466_be.restdto.statistics.response.StatisticsResponseDTO;

import java.util.List;

public interface StatisticsRestService {
    StatisticsResponseDTO getOrderedPlanStatistics(String timePeriod, String service);
    DashboardStatisticsDTO getGlobalStats();
    StatisticsResponseDTO countTotalOrderedPlansByService();
}
