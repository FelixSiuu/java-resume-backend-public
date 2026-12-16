package com.felixsiu.resume.service.workingexperience;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.felixsiu.resume.model.entity.KeyResponsibilities;
import com.felixsiu.resume.repository.KeyResponsibilitiesMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeyResponsibilityService extends ServiceImpl<KeyResponsibilitiesMapper, KeyResponsibilities> {
		
		/**
		 * query key responsibilities by user id
		 *
		 * @param userId user id
		 * @return List<KeyResponsibilities>
		 */
		public List<KeyResponsibilities> queryListByUserId(String userId) {
				return this.list(new LambdaQueryWrapper<KeyResponsibilities>()
								.eq(KeyResponsibilities::getUserId, userId)
				);
		}
		
		/**
		 * insert batch key responsibilities
		 *
		 * @param keyResponsibilitiesList entity list
		 * @return bool
		 */
		public boolean insertBatch(List<KeyResponsibilities> keyResponsibilitiesList) {
				return this.saveBatch(keyResponsibilitiesList);
		}
		
		/**
		 * delete by user id and working id
		 *
		 * @param workingId working_experience.id
		 * @param userId    user id
		 * @return bool
		 */
		public boolean deleteByUserIdAndWorkingId(Integer workingId, String userId) {
				return this.remove(new LambdaQueryWrapper<KeyResponsibilities>()
								.eq(KeyResponsibilities::getUserId, userId)
								.eq(KeyResponsibilities::getWorkingId, workingId)
				);
		}
}
