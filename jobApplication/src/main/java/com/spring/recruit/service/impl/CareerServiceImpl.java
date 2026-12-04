package com.spring.recruit.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spring.recruit.repository.CareerRepository;
import com.spring.recruit.service.CareerService;
import com.spring.recruit.util.CommonUtil;
import com.spring.recruit.vo.CareerVo;
import com.spring.recruit.vo.RecruitVo;



@Service
public class CareerServiceImpl implements CareerService{
	
	private static final Logger logger = LoggerFactory.getLogger(CareerServiceImpl.class);

	@Autowired
	private CareerRepository careerRepository;

	@Override
	public int saveCareer(RecruitVo recruitVo) {
		int count = 0; // 저장한 건수
		
		// 화면에서 삭제한 항목 먼저 DELETE
		if (recruitVo.getDeleteCareerSeqList() != null) {
			logger.info("Career 삭제 요청 {}건", recruitVo.getDeleteCareerSeqList().size());
			for (String carSeq : recruitVo.getDeleteCareerSeqList()) {
				CareerVo deleteVo = new CareerVo();
				deleteVo.setSeq(recruitVo.getSeq());
				deleteVo.setCarSeq(carSeq);
				
				count += careerRepository.deleteCareer(deleteVo);
			}
		}

		// 추가/수정할 목록이 없음. 삭제 건수만 return
		if (recruitVo.getCareerList() == null) {
			return count;
		}
		
		// INSERT / UPDATE
		for (CareerVo career : recruitVo.getCareerList()) {
			if (isEmptyCareer(career)) {
				continue; // 빈 행은 건너뜀
			}
			career.setSeq(recruitVo.getSeq()); // FK : 어느 지원자의 경력인지

			// carSeq가 비어 있으면 새로 추가한 경력 -> INSERT 수행
			if (career.getCarSeq() == null || career.getCarSeq().isEmpty()) {
				count += careerRepository.insertCareer(career);
			} else {
				count += careerRepository.updateCareer(career);
			}
		}
		return count;
	}

	@Override
	public List<CareerVo> selectCareerListBySEQ(String seq) {
		return careerRepository.selectCareerListBySEQ(seq);
	}

	@Override
	public int deleteCareer(CareerVo careerVo) {
		return careerRepository.deleteCareer(careerVo);
	}
	
	/**
	 * 경력사항 기간을 출력 형식에 맞춤
	 */
	@Override
	public String getTotalPeriod(List<CareerVo> careerList) {
		// 경력 없음
		if (careerList == null || careerList.isEmpty()) {
			return "경력 없음";
		}
		
		long totalPeriod = 0;
		for (CareerVo careerVo : careerList) {
			totalPeriod += CommonUtil.getMonths(careerVo.getStartPeriod(), careerVo.getEndPeriod());
		}
		return "경력 " + CommonUtil.formatPeriod(totalPeriod);
	}

	private boolean isEmptyCareer(CareerVo career) {
        return CommonUtil.isBlank(career.getCompName())
                && CommonUtil.isBlank(career.getStartPeriod())
                && CommonUtil.isBlank(career.getEndPeriod())
                && CommonUtil.isBlank(career.getTask())
                && CommonUtil.isBlank(career.getLocation());
	}
}
