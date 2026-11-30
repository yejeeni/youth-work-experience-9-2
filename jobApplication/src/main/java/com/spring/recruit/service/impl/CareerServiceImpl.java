package com.spring.recruit.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.spring.recruit.repository.CareerRepository;
import com.spring.recruit.service.CareerService;
import com.spring.recruit.vo.CareerVo;
import com.spring.recruit.vo.RecruitVo;

@Service
public class CareerServiceImpl implements CareerService{

	@Autowired
	private CareerRepository careerRepository;

	@Override
	public int saveCareer(RecruitVo recruitVo) {
		int count = 0; // 저장한 건수
		if (recruitVo.getCareerList() == null) {
			return count;
		}
		
		for (CareerVo career : recruitVo.getCareerList()) {
			if (isEmptyCareer(career)) {
				continue;
			}
			career.setSeq(recruitVo.getSeq());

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
	
    private boolean isEmptyCareer(CareerVo career) {
        return isBlank(career.getCompName())
                && isBlank(career.getStartPeriod())
                && isBlank(career.getEndPeriod())
                && isBlank(career.getTask())
                && isBlank(career.getLocation());
	}
	
	private boolean isBlank(String str) {
	        return str == null || str.trim().isEmpty();
	}

}
