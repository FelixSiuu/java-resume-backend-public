package com.felixsiu.resume.service.contactmessage;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.felixsiu.resume.model.entity.ContactMessage;
import com.felixsiu.resume.repository.ContactMessageMapper;
import org.springframework.stereotype.Service;

@Service
public class ContactMessageBaseService extends ServiceImpl<ContactMessageMapper, ContactMessage> {
		
		/**
		 * insert a new message to db
		 *
		 * @param contactMessage entity
		 * @return bool
		 */
		public boolean insert(ContactMessage contactMessage) {
				return this.save(contactMessage);
		}
		
		/**
		 * update notify_status column by id
		 *
		 * @param id           row id
		 * @param notifyStatus new notify status
		 * @return bool
		 */
		public boolean updateNotifyStatusById(Integer id, String notifyStatus) {
				ContactMessage contactMessage = new ContactMessage();
				contactMessage.setId(id);
				contactMessage.setNotifyStatus(notifyStatus);
				return this.updateById(contactMessage);
		}
}
