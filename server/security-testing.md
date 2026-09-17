# Security Testing

## 1. Broken Object-Level Authorization (BOLA) ❌

Can User A accessing User B conversations, messages, files. by changing id.

For conversations. i get the user conversations from the bearer jwt token sent with Authorization header, which means u have to be authenticated to get one. so User B will never get User A conversations.

In terms of files. currently i am only have Users profile photo. which is a public API endpoint. so any one can view it.

Regarding the messages. I have three users (UserA, UserB, UserC) and there is conversation between (UserB, UserC). And the endpoint that returns conversation messages is as follow `/api/v1/conversation/{conversationId}/message`.  
This means UserA should never be able to see messages in the conversation between UserB and UserC. i tested that scenario. and the surprise is: Actually userA can see them :/.

When i went back to the service that is responsible for this job. i discovered that i didnt check if the user who is making the request he was actually part of that conversation

this is the initial logic:

```java
public List<WsChatMessageResponse> getConversationMessages(Long conversationId) {
		List<Message> messages = messageRepo.findMessagesRelatedToConversation(conversationId);
		List<WsChatMessageResponse> wsChatMessageResponse = messages
				.stream()
				.map(msg -> WsChatMessageResponse
						.builder()
						.id(msg.getId())
						.sender(UserSearchResponse
								.builder()
								.id(msg.getSender().getId())
								.email(msg.getSender().getEmail())
								.firstName(msg.getSender().getFirstName())
								.lastName(msg.getSender().getLastName())
								.profileUrl(msg.getSender().getProfileUrl())
								.build())
						.conversationId(conversationId)
						.content(msg.getContent())
						.type(msg.getType())
						.createdAt(msg.getCreatedAt())
						.lastUpdatedAt(msg.getLastUpdatedAt())
						.isEdited(msg.isEdited())
						.attachments(msg.getMessageAttachments().stream()
								.map(att -> WsChatMessageAttachment.builder()
										.id(att.getId())
										.url(att.getUrl())
										.type(att.getType())
										.build())
								.toList())
						.build())
				.toList();
		return wsChatMessageResponse;
	}
```

and this is the secured one:

```java
public List<WsChatMessageResponse> getConversationMessages(Long conversationId) {
		boolean isMember = conversationMemberRepo.existsByConversationIdAndUserEmail(conversationId,
				currentUserService.getEmail());
		if (!isMember)
			throw new AppError(HttpStatus.FORBIDDEN, "Forbidden");
		List<Message> messages = messageRepo.findMessagesRelatedToConversation(conversationId);
		List<WsChatMessageResponse> wsChatMessageResponse = messages
				.stream()
				.map(msg -> WsChatMessageResponse
						.builder()
						.id(msg.getId())
						.sender(UserSearchResponse
								.builder()
								.id(msg.getSender().getId())
								.email(msg.getSender().getEmail())
								.firstName(msg.getSender().getFirstName())
								.lastName(msg.getSender().getLastName())
								.profileUrl(msg.getSender().getProfileUrl())
								.build())
						.conversationId(conversationId)
						.content(msg.getContent())
						.type(msg.getType())
						.createdAt(msg.getCreatedAt())
						.lastUpdatedAt(msg.getLastUpdatedAt())
						.isEdited(msg.isEdited())
						.attachments(msg.getMessageAttachments().stream()
								.map(att -> WsChatMessageAttachment.builder()
										.id(att.getId())
										.url(att.getUrl())
										.type(att.getType())
										.build())
								.toList())
						.build())
				.toList();
		return wsChatMessageResponse;
	}
```

Now the unenrolled user will get:

```java
{
  "success": false,
  "message": "Forbidden",
  "data": null
}
```

## 2. SQL Injection ✅

SQL Injection is when you send malicious sql statement as input to your API endpoints.  

Since i use JPA Repository i am already safe from sql injection because i use *Parametrized Inputs* not concatenate them directly.

## 3. Broken Authentication / Jwt attacks ✅

Broken Authentication or Jwt attacks includes (modified jwt, expired one, missing token).

I tested my app against thest jwt attacks scenarios:

- **Modified jwt**: autenticating as UserA and UserB, get the UserB jwt payload and place it in UserA payload. the response was `Unauthorized`.response.
- **Expired jwt**: using an expired jwt results in `Unauthorized` response.
- **Missing token**: calling authenticated endpoint without jwt results in `Unauthorized` response.

## 4. Broken Function-Level Authorization ✅ 

Can normal user have access to admin-only endpoints.

Since i didn't have any admin-only operations yet in my app, i will consider this test as a passed test. because i already have a `role` field in my `users` table which hold `ROLE_USER | ROLE_ADMIN`. and with help of **Spring Security** and its authorization annotations such as *@EnableMethodSecurity && @preAuthorize* it will be easy to check if user has authority to do something or not.

e.g:

```java
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@EnableMethodSecurity
public class UserController {
	private final UserService userService;

	...

	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{userId}")
	public String deleteUser(@PathVariable Long userId) {
		return "Admin only operation - delete user with id: " + userId;
	}
}
```

## 5. XSS ✅

XSS is Cross Site Scripting. 

I tried to send `<script>alert("xss")</script>` or `<img src="x" onerror="alert('xss')"/>` as chat message, or display them in the ui. since i use React as UI library. it is automatically skip or renders html as normal text, so no Javascript get executed.

## 6. CORS ✅

CORS means Cross-Origin Resource Sharing. Prevents not-allowed origins from sending requests to your server.

With cors configurations u controle wich origins are allowed to communicate with ur server, which http request methods, headers are allowed.

I am already configured cors in my app using spring security:

```java
@Bean
CorsConfigurationSource corsConfigurationSource() {
	CorsConfiguration config = new CorsConfiguration();

	config.setAllowedOrigins(List.of("http://localhost:5173", "http://127.0.0.1:5173"));
	config.setAllowedMethods(List.of(
			"GET",
			"POST",
			"PUT",
			"DELETE",
			"PATCH",
			"OPTIONS"));
	config.setAllowedHeaders(List.of("*"));
	config.setAllowCredentials(true);
	UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

	source.registerCorsConfiguration("/**", config);

	return source;
}
```

## 7. Unrestricted Resource Consumption / Dos ❌

Heppens when a client sends huge/repeated http request at once.  

The obvious solution for this attack is to **Rate Limit** API endpoints by setting how much requests can a client send in a predefined amount of time.number

My app didn't handle this case yet. 

To rate limit our app, we could implement the algorithm from scratch or just use an external maven library like *Bucket4j*.

As the saying gose *Dont reinvent the wheel.* i will use *Bucket4j* which uses **bucket algorithm** to rate limit our endpoints.

The first thing is to create **Rate Limit Service** which contains our bucket4j configuration. and as an initial move, i will set the limit 20req/minute.

```java
@Service
@RequiredArgsConstructor
public class RateLimitService {
	private final int capacity = 20;
	private final long minutesDuration = 1;
	private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

	public Bucket resolveBucket(String key) {
		return buckets.computeIfAbsent(key, k -> createBucket());
	}

	public Bucket createBucket() {
		Bandwidth limit = Bandwidth.builder()
				.capacity(capacity)
				.refillGreedy(
						capacity,
						Duration.ofMinutes(minutesDuration))
				.build();

		Bucket bucket = Bucket.builder().addLimit(limit).build();
		return bucket;
	}
}
```

After that we shoul create **Rate Limit Filter** which catches the request before it hit the controller.  

```java
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {
	private final RateLimitService rateLimitService;
	private final ObjectMapper mapper = new ObjectMapper();

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		String key = getClientKey(request);

		Bucket clientBucket = rateLimitService.resolveBucket(key);

		if (!clientBucket.tryConsume(1)) {
			ApiResponse<Void> responseBody = new ApiResponse<Void>(false, "Too many requests for -> " + key, null);
			response.setContentType("application/json");
			response.setStatus(429);
			response.getWriter().write(mapper.writeValueAsString(responseBody));
			return;
		}

		doFilter(request, response, filterChain);
	}

	private String getClientKey(HttpServletRequest request) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication != null && authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken)) {
			return "user:" + authentication.getName();
		}

		return "ip:" + request.getRemoteAddr();
	}
}
```

The bucket key can be either **user:userEmail** if the request comes from an authenticated user. or **ip:remoteAddress** if the request comes from unauthenticated user, this request will be from endpoints like */api/v1/auth/..*

The rate limit filter should be registered after the **Jwt Filter** so we can have access to **Security Context Holder**.

And of course we could separate client limits over endpoints, so different endpoints will have different rate limit. but that is not the purpose of this test.

Finally, this setup will results in response status of **429** if the client exceeds the limit: 

```java
{
	success: false,
	message: "Too many requests",
	data: null
}
```

## 8. File Upload Attacks ❌

Like sending malicious filenames, executable files, oversized files.

By now. I am only have one endpoint that accept file upload which is `/api/v1/user/me/profile-image` which updates user profile photo.

This is what my logic looks like:

```java
// UserController
@PatchMapping(value = "/me/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ApiResponse<String> updateUserProfileImage(@RequestPart("file") MultipartFile file) throws IOException {
	String newProfilePath = userService.updateUserProfileImage(file);
	return new ApiResponse<String>(true, "Profile updated successfuly", newProfilePath);
}

// UserService

@Transactional
public String updateUserProfileImage(MultipartFile file) throws IOException {
	String contentType = file.getContentType();
	if (contentType == null ||
			!Set.of("image/jpeg", "image/png", "image/webp").contains(contentType)) {
		throw new AppError(HttpStatus.BAD_REQUEST, "File type is not supported!");
	}
	User user = userRepo.findByEmail(currentUserService.getEmail()).orElseThrow();
	String newProfileImgPath = fileStorageService.save(file, FileCategory.PROFILE_IMAGE, user.getId());
	user.setProfileUrl(newProfileImgPath);
	return newProfileImgPath;
}

// FileStorageService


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
```

Whith this setup i was:
- **Secured** against **Path Traversal via filename && Arbitrary Filenames**: by generating stored file names automaticaly.
- **Not Secured** against **Oversized Upload**: because i didnt have a mechanisme that prevent oversized uploads yet.
- **Secured** agains **Unauthenticated Requests**: because a client should be authenticated then he can change his profile image.
- **Mostly Secured** against **Not Supported File Types**.

So. The solution for **Oversized Upload** is one of the two options.
- Hardcoding a logic that restrict uploaded file size.
- Enforce a file size limit globally through Spring's multipart configuration.

but it seems that option one is more appropirated. so the solution was:

```java
// UserService

private final int profileImageMaximumSize = 1 * 1024 * 1024; // 1MB

@Transactional
public String updateUserProfileImage(MultipartFile file) throws IOException {
	String contentType = file.getContentType();
	if (contentType == null ||
			!Set.of("image/jpeg", "image/png", "image/webp").contains(contentType)) {
		throw new AppError(HttpStatus.BAD_REQUEST, "File type is not supported!");
	}
	if(file.getSize() > profileImageMaximumSize) throw new AppError(HttpStatus.BAD_REQUEST, "File is too large!");
	User user = userRepo.findByEmail(currentUserService.getEmail()).orElseThrow();
	String newProfileImgPath = fileStorageService.save(file, FileCategory.PROFILE_IMAGE, user.getId());
	user.setProfileUrl(newProfileImgPath);
	return newProfileImgPath;
}
```

## 9. Mass Assignment / Property Authorization ✅

-> Can the client modify fields that they are not supposed to control?

Since all my endpoint Controllers / Services request bodies types are controlled by DTOs, i am supposed to be secured against this attack.  
Because i control every request types/fields.

## 10. WebSocket Authorization Attacks ❌

-> Can connected user send message to a conversations they arent authorized to access?.

My **ChatController** is:

```java

@Controller
@RequiredArgsConstructor
public class ChatController {
	private final UserRepo userRepo;
	private final ConversationRepo conversationRepo;
	private final MessageRepo messageRepo;
	private final WebSocketService webSocketService;

	@MessageMapping("/chat")
	public void sendMessage(WsChatMessageRequest messageRequest) {

		User sender = userRepo.findByEmail(messageRequest.sender().email()).orElseThrow();
		Conversation conversation = conversationRepo.findById(messageRequest.conversationId()).orElseThrow();

		Message message = Message
				.builder()
				.content(messageRequest.content())
				.type(messageRequest.type())
				.sender(sender)
				.conversation(conversation)
				.build();

		Message savedMessage = messageRepo.save(message);

		WsChatMessageDTOs.WsChatMessageResponse messageResponse = WsChatMessageResponse
				.builder()
				.id(savedMessage.getId())
				.sender(messageRequest.sender())
				.receiver(messageRequest.receiver())
				.conversationId(conversation.getId())
				.content(savedMessage.getContent())
				.type(savedMessage.getType())
				.createdAt(savedMessage.getCreatedAt())
				.lastUpdatedAt(savedMessage.getLastUpdatedAt())
				.isEdited(savedMessage.isEdited())
				.build();

		webSocketService.sendConversationMessage(
				messageRequest.conversationId(),
				WsEvent
						.<WsChatMessageResponse>builder()
						.type(WsEventType.MESSAGE)
						.payload(messageResponse)
						.build());

		webSocketService.sendUserNotification(
				messageRequest.receiver().email(),
				WsEvent
						.<WsChatMessageResponse>builder()
						.type(WsEventType.NOTIFICATION_MESSAGE_ARRIVED)
						.payload(messageResponse)
						.build());
	}
}
```

which has two major security issues:
- I am trusting the sender email supplied by ws client. so User A can send a message in the name of User B.
- I have no conversation membership check.

So the solutions are:
- I should get the sender id/email from the Spring Security
- I should check if the sender actualy a member in that conversation

Now, the secured version is:

```java
@MessageMapping("/chat")
public void sendMessage(WsChatMessageRequest messageRequest, Principal principal) {

	User sender = userRepo.findByEmail(principal.getName()).orElseThrow();
	Conversation conversation = conversationRepo.findById(messageRequest.conversationId()).orElseThrow();

	boolean isMember = conversationMemberRepo.existsByConversationIdAndUserEmail(conversation.getId(), sender.getEmail());

	if (!isMember) return ;

	Message message = Message
			.builder()
			.content(messageRequest.content())
			.type(messageRequest.type())
			.sender(sender)
			.conversation(conversation)
			.build();

	Message savedMessage = messageRepo.save(message);

	WsChatMessageDTOs.WsChatMessageResponse messageResponse = WsChatMessageResponse
			.builder()
			.id(savedMessage.getId())
			.sender(messageRequest.sender())
			.receiver(messageRequest.receiver())
			.conversationId(conversation.getId())
			.content(savedMessage.getContent())
			.type(savedMessage.getType())
			.createdAt(savedMessage.getCreatedAt())
			.lastUpdatedAt(savedMessage.getLastUpdatedAt())
			.isEdited(savedMessage.isEdited())
			.build();

	webSocketService.sendConversationMessage(
			messageRequest.conversationId(),
			WsEvent
					.<WsChatMessageResponse>builder()
					.type(WsEventType.MESSAGE)
					.payload(messageResponse)
					.build());

	webSocketService.sendUserNotification(
			messageRequest.receiver().email(),
			WsEvent
					.<WsChatMessageResponse>builder()
					.type(WsEventType.NOTIFICATION_MESSAGE_ARRIVED)
					.payload(messageResponse)
					.build());
}
```

The **Principal** dependency injected. is came from **JwtChannelInterceptor** which is like Jwt filter but for Websocket channels. he checks the jwt token sent with ws header if it is valid or not.