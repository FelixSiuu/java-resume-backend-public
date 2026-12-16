package com.felixsiu.resume.service.about;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.felixsiu.resume.model.entity.About;
import com.felixsiu.resume.repository.AboutMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AboutBaseService extends ServiceImpl<AboutMapper, About> {
		
		/**
		 * query about list by user id
		 *
		 * @param userId user id
		 * @return List<About>
		 */
		public List<About> queryListByUserId(String userId) {
				return this.list(new LambdaQueryWrapper<About>()
								.eq(About::getUserId, userId)
				);
		}
		
		/**
		 * update about by user id and PK
		 *
		 * @param id            PK
		 * @param userId        user id
		 * @param paragraph     text
		 * @param paragraphZhHk text TC
		 * @param paragraphZhCn text SC
		 * @return bool
		 */
		public boolean updateByUserIdAndPK(
						Integer id,
						String userId,
						String paragraph,
						String paragraphZhHk,
						String paragraphZhCn
		) {
				return this.update(new LambdaUpdateWrapper<About>()
								.eq(About::getId, id)
								.eq(About::getUserId, userId)
								.set(About::getParagraph, paragraph)
								.set(About::getParagraphZhHk, paragraphZhHk)
								.set(About::getParagraphZhCn, paragraphZhCn)
				);
		}
		
		/**
		 * insert about
		 *
		 * @param about entity
		 * @return bool
		 */
		public boolean insert(About about) {
				return this.save(about);
		}
		
		/**
		 * delete by user id and PK
		 *
		 * @param id     PK
		 * @param userId user id
		 * @return bool
		 */
		public boolean deleteByUserIdAndPK(Integer id, String userId) {
				return this.remove(new LambdaQueryWrapper<About>()
								.eq(About::getUserId, userId)
								.eq(About::getId, id)
				);
		}
}
