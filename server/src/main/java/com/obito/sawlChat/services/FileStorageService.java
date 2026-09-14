package com.obito.sawlChat.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import com.obito.sawlChat.enums.FileCategory;

@Service
public class FileStorageService {
	private Path uploadsDir = Path.of("uploads");
	private Path profilesDir = uploadsDir.resolve("profiles");
	private Path msgAttachsDir = uploadsDir.resolve("message-attachments");

	/**
	 * @param file
	 * @param category
	 * @param ownerId  if category is PROFILE_IMAGE so this will be userId,
	 *                 GROUP_IMAGE -> groupId, MESSAGE_ATTACH -> null
	 */
	public String save(MultipartFile file, FileCategory category, Long ownerId) throws IOException {

		String originalFilename = file.getOriginalFilename();
		String extension = originalFilename.substring(originalFilename.lastIndexOf("."));

		Path storedFilePath;

		if (category == FileCategory.PROFILE_IMAGE) {
			storedFilePath = profilesDir.resolve("user-" + ownerId + extension);
			Files.deleteIfExists(storedFilePath);
		} else if (category == FileCategory.GROUP_IMAGE) {
			storedFilePath = profilesDir.resolve("group-" + ownerId + extension);
			Files.deleteIfExists(storedFilePath);
		} else {
			storedFilePath = msgAttachsDir.resolve("attachment-" + NanoIdUtils.randomNanoId() + extension);
		}

		file.transferTo(storedFilePath);

		return "/" + storedFilePath.toString();
	}
}
