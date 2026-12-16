package com.felixsiu.resume.service.workingexperience;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.felixsiu.resume.model.entity.WorkingExperience;
import com.felixsiu.resume.repository.WorkingExperienceMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkingExperienceBaseService extends ServiceImpl<WorkingExperienceMapper, WorkingExperience> {
		
		/**
		 * query working experience list by user id,
		 * 最新的數據排在前頭，根據id進行倒序獲取
		 *
		 * @param userId user id
		 * @return List<WorkingExperience>
		 */
		public List<WorkingExperience> queryListByUserId(String userId) {
				return this.list(new LambdaQueryWrapper<WorkingExperience>()
								.eq(WorkingExperience::getUserId, userId)
								.orderByDesc(WorkingExperience::getId));
		}
		
		/**
		 * update working experience by user id and PK
		 *
		 * @param id           PK
		 * @param userId       user id
		 * @param startDate    start date
		 * @param endDate      end date
		 * @param jobTitle     job title
		 * @param jobTitleZhHk job title TC
		 * @param jobTitleZhCn job title SC
		 * @param company      company
		 * @param companyZhHk  company TC
		 * @param companyZhCn  company SC
		 * @param location     location
		 * @param locationZhHk location TC
		 * @param locationZhCn location SC
		 * @return bool
		 */
		public boolean updateByUserIdAndPK(
						Integer id,
						String userId,
						String startDate,
						String endDate,
						String jobTitle,
						String jobTitleZhHk,
						String jobTitleZhCn,
						String company,
						String companyZhHk,
						String companyZhCn,
						String location,
						String locationZhHk,
						String locationZhCn
		) {
				return this.update(new LambdaUpdateWrapper<WorkingExperience>()
								.eq(WorkingExperience::getId, id)
								.eq(WorkingExperience::getUserId, userId)
								.set(WorkingExperience::getStartDate, startDate)
								.set(WorkingExperience::getEndDate, endDate)
								.set(WorkingExperience::getJobTitle, jobTitle)
								.set(WorkingExperience::getJobTitleZhHk, jobTitleZhHk)
								.set(WorkingExperience::getJobTitleZhCn, jobTitleZhCn)
								.set(WorkingExperience::getCompany, company)
								.set(WorkingExperience::getCompanyZhHk, companyZhHk)
								.set(WorkingExperience::getCompanyZhCn, companyZhCn)
								.set(WorkingExperience::getLocation, location)
								.set(WorkingExperience::getLocationZhHk, locationZhHk)
								.set(WorkingExperience::getLocationZhCn, locationZhCn)
				);
		}
		
		/**
		 * insert new working experience
		 *
		 * @param workingExperience entity
		 * @return bool
		 */
		public boolean insert(WorkingExperience workingExperience) {
				return this.save(workingExperience);
		}
		
		/**
		 * delete  by user id and PK
		 *
		 * @param id     PK
		 * @param userId user id
		 * @return bool
		 */
		public boolean deleteByUserIdAndPK(Integer id, String userId) {
				return this.remove(new LambdaQueryWrapper<WorkingExperience>()
								.eq(WorkingExperience::getUserId, userId)
								.eq(WorkingExperience::getId, id)
				);
		}
}
