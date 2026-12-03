package com.felixsiu.resume.service.tinify;

import com.felixsiu.resume.exception.BusinessException;
import com.felixsiu.resume.model.ErrorMap;
import com.tinify.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.lang.Exception;

@Service
@Slf4j
public class TinifyCompressService {
		
		public byte[] compress(byte[] sourceData) {
				try {
						return Tinify.fromBuffer(sourceData).toBuffer();
				} catch (AccountException e) {
						log.error("Tinify AccountException: error message is: {}", e.getMessage());
				} catch (ClientException e) {
						log.error("Tinify ClientException: error message is: {}", e.getMessage());
				} catch (ServerException e) {
						log.error("Tinify ServerException: error message is: {}", e.getMessage());
				} catch (ConnectionException e) {
						log.error("Tinify ConnectionException: error message is: {}", e.getMessage());
				} catch (Exception e) {
						log.error("Tinify Exception: error message is: {}", e.getMessage());
				}
				throw new BusinessException(ErrorMap.COMPRESSED_FILE_FAILED);
		}
}
