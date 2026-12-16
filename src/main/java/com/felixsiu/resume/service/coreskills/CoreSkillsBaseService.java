package com.felixsiu.resume.service.coreskills;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.felixsiu.resume.model.entity.CoreSkills;
import com.felixsiu.resume.repository.CoreSkillsMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CoreSkillsBaseService extends ServiceImpl<CoreSkillsMapper, CoreSkills> {
		
		/**
		 * query skills list by user id
		 *
		 * @param userId user id
		 * @return List<CoreSkills>
		 */
		public List<CoreSkills> queryListByUserId(String userId) {
				return this.list(new LambdaQueryWrapper<CoreSkills>()
								.eq(CoreSkills::getUserId, userId)
				);
		}
		
		/**
		 * update skill by user id and PK
		 *
		 * @param id          PK
		 * @param userId      user id
		 * @param summary     summary
		 * @param summaryZhHk summary TC
		 * @param summaryZhCn summary SC
		 * @param details     details
		 * @param detailsZhHk details TC
		 * @param detailsZhCn details SC
		 * @return bool
		 */
		public boolean updateByUserIdAndPK(
						Integer id,
						String userId,
						String summary,
						String summaryZhHk,
						String summaryZhCn,
						String details,
						String detailsZhHk,
						String detailsZhCn
		) {
				return this.update(new LambdaUpdateWrapper<CoreSkills>()
								.eq(CoreSkills::getId, id)
								.eq(CoreSkills::getUserId, userId)
								.set(CoreSkills::getSummary, summary)
								.set(CoreSkills::getSummaryZhHk, summaryZhHk)
								.set(CoreSkills::getSummaryZhCn, summaryZhCn)
								.set(CoreSkills::getDetails, details)
								.set(CoreSkills::getDetailsZhHk, detailsZhHk)
								.set(CoreSkills::getDetailsZhCn, detailsZhCn)
				);
		}
		
		/**
		 * insert core skills
		 *
		 * @param coreSkills entity
		 * @return bool
		 */
		public boolean insert(CoreSkills coreSkills) {
				return this.save(coreSkills);
		}
		
		/**
		 * delete by user id and PK
		 *
		 * @param id     PK
		 * @param userId user id
		 * @return bool
		 */
		public boolean deleteByUserIdAndPK(Integer id, String userId) {
				return this.remove(new LambdaQueryWrapper<CoreSkills>()
								.eq(CoreSkills::getUserId, userId)
								.eq(CoreSkills::getId, id)
				);
		}
}
