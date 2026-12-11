package com.felixsiu.resume.service.contact;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.felixsiu.resume.model.entity.Contact;
import com.felixsiu.resume.repository.ContactMapper;
import org.springframework.stereotype.Service;

@Service
public class ContactBaseService extends ServiceImpl<ContactMapper, Contact> {
		
		/**
		 * query contact by user id
		 *
		 * @param userId user id
		 * @return Contact
		 */
		public Contact selectOne(String userId) {
				return this.getOne(new LambdaQueryWrapper<Contact>()
								.eq(Contact::getUserId, userId)
				);
		}
}
