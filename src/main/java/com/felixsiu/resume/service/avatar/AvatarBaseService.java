package com.felixsiu.resume.service.avatar;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.felixsiu.resume.model.entity.Avatar;
import com.felixsiu.resume.repository.AvatarMapper;
import org.springframework.stereotype.Service;

@Service
public class AvatarBaseService extends ServiceImpl<AvatarMapper, Avatar> {
		
		/**
		 * get row by user id
		 *
		 * @param userId user id
		 * @return Avatar
		 */
		public Avatar getAvatarByUserId(String userId) {
				return this.getOne(new LambdaQueryWrapper<Avatar>()
								.eq(Avatar::getUserId, userId)
								.isNotNull(Avatar::getImagePath)
								.orderByDesc(Avatar::getId)
								.last("LIMIT 1")
				);
		}
		
		/**
		 * insert a new Avatar
		 *
		 * @param userId      user id
		 * @param contentType image type
		 * @param fileSize    file size
		 * @param imageData   BLOB data
		 * @return boolean
		 */
		public boolean insertAvatar(String userId, String contentType, Integer fileSize, byte[] imageData, String imagePath) {
				Avatar avatar = new Avatar();
				avatar.setUserId(userId);
				avatar.setContentType(contentType);
				avatar.setFileSize(fileSize);
				avatar.setImageData(imageData);
				avatar.setImagePath(imagePath);
				return this.save(avatar);
		}
		
		/**
		 * delete row by user id
		 *
		 * @param userId user id
		 * @return bool
		 */
		public boolean deleteAvatarByUserIdAndImagePath(String userId, String imagePath) {
				return this.remove(new LambdaQueryWrapper<Avatar>()
								.eq(Avatar::getUserId, userId)
								.eq(Avatar::getImagePath, imagePath)
				);
		}
}
