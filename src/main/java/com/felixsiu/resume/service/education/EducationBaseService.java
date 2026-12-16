package com.felixsiu.resume.service.education;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.felixsiu.resume.model.entity.Education;
import com.felixsiu.resume.repository.EducationMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EducationBaseService extends ServiceImpl<EducationMapper, Education> {
		
		/**
		 * query education list by user id
		 * 最新的數據排在前頭，根據id進行倒序獲取
		 *
		 * @param userId user id
		 * @return List<Education>
		 */
		public List<Education> queryListByUserId(String userId) {
				return this.list(new LambdaQueryWrapper<Education>()
								.eq(Education::getUserId, userId)
								.orderByDesc(Education::getId));
		}
		
		/**
		 * update education by user id and PK
		 *
		 * @param id     PK
		 * @param userId user id
		 * @return bool
		 */
		public boolean updateByUserIdAndPK(
						Integer id,
						String userId,
						String startDate,
						String endDate,
						String institution,
						String institutionZhHk,
						String institutionZhCn,
						String major,
						String majorZhHk,
						String majorZhCn,
						String location,
						String locationZhHk,
						String locationZhCn,
						String degree,
						String degreeZhHk,
						String degreeZhCn
		) {
				return this.update(new LambdaUpdateWrapper<Education>()
								.eq(Education::getId, id)
								.eq(Education::getUserId, userId)
								.set(Education::getStartDate, startDate)
								.set(Education::getEndDate, endDate)
								.set(Education::getInstitution, institution)
								.set(Education::getInstitutionZhHk, institutionZhHk)
								.set(Education::getInstitutionZhCn, institutionZhCn)
								.set(Education::getMajor, major)
								.set(Education::getMajorZhHk, majorZhHk)
								.set(Education::getMajorZhCn, majorZhCn)
								.set(Education::getLocation, location)
								.set(Education::getLocationZhHk, locationZhHk)
								.set(Education::getLocationZhCn, locationZhCn)
								.set(Education::getDegree, degree)
								.set(Education::getDegreeZhHk, degreeZhHk)
								.set(Education::getDegreeZhCn, degreeZhCn)
				);
		}
		
		/**
		 * insert new education
		 *
		 * @param education entity
		 * @return bool
		 */
		public boolean insert(Education education) {
				return this.save(education);
		}
		
		/**
		 * delete by user id and PK
		 *
		 * @param id     PK
		 * @param userId user id
		 * @return bool
		 */
		public boolean deleteByUserIdAndPK(Integer id, String userId) {
				return this.remove(new LambdaQueryWrapper<Education>()
								.eq(Education::getUserId, userId)
								.eq(Education::getId, id)
				);
		}
		
}
