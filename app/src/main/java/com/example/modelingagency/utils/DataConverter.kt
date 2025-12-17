package com.example.modelingagency.utils

import android.util.Log
import com.example.modelingagency.api.models.*
import com.example.modelingagency.data.model.*
import com.google.gson.JsonObject
import java.text.SimpleDateFormat
import java.util.*

object DataConverter {
    
    private val dateFormat = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }
    
    // User conversions
    fun UserBasicApi.toUser(): User {
        return User(
            id = this.id,
            email = "", // Not available in basic user info
            displayName = this.displayName,
            firstName = null,
            lastName = null,
            phone = null,
            profileImageUrl = this.profileImageUrl,
            role = UserRole.ADMIN, // Assume admin for casting creators
            isActive = true,
            dateOfBirth = null,
            gender = null,
            height = null,
            weight = null,
            measurements = null,
            eyeColor = null,
            hairColor = null,
            experience = ExperienceLevel.ADVANCED, // Default for admins
            location = null,
            portfolio = emptyList(),
            lastLogin = null,
            createdAt = Date(),
            updatedAt = Date()
        )
    }
    
    fun UserApi.toUser(): User {
        return User(
            id = this.id,
            email = this.email ?: "", // Provide default for missing email
            displayName = this.displayName,
            firstName = this.firstName,
            lastName = this.lastName,
            phone = this.phone,
            profileImageUrl = this.profileImageUrl,
            role = if (this.role == "admin") UserRole.ADMIN else UserRole.USER,
            isActive = this.isActive ?: true, // Provide default for missing isActive
            dateOfBirth = this.dateOfBirth,
            gender = this.gender,
            height = this.height,
            weight = this.weight,
            measurements = this.measurements?.let { measurements ->
                com.example.modelingagency.data.model.Measurements(
                    chest = measurements.chest,
                    waist = measurements.waist,
                    hips = measurements.hips,
                    bust = measurements.bust,
                    cup = measurements.cup,
                    collar = measurements.collar,
                    suit = measurements.suit,
                    shoe = measurements.shoe
                )
            },
            eyeColor = this.eyeColor,
            hairColor = this.hairColor,
            experience = when (this.experience?.lowercase()) {
                "beginner" -> ExperienceLevel.BEGINNER
                "intermediate" -> ExperienceLevel.INTERMEDIATE
                "advanced" -> ExperienceLevel.ADVANCED
                else -> ExperienceLevel.BEGINNER
            },
            location = this.location?.let { location ->
                com.example.modelingagency.data.model.Location(
                    city = location.city,
                    state = location.state,
                    country = location.country
                )
            },
            bio = this.bio,
            socialMedia = this.socialMedia?.let { socialMedia ->
                com.example.modelingagency.data.model.SocialMedia(
                    instagram = socialMedia.instagram,
                    facebook = socialMedia.facebook,
                    twitter = socialMedia.twitter,
                    website = socialMedia.website
                )
            },
            portfolio = this.portfolio?.map { portfolioItem ->
                com.example.modelingagency.data.model.PortfolioItem(
                    id = portfolioItem.id,
                    imageUrl = portfolioItem.imageUrl,
                    imageUrls = portfolioItem.imageUrls ?: emptyList(),
                    description = portfolioItem.description,
                    category = portfolioItem.category,
                    height = portfolioItem.height,
                    chest = portfolioItem.chest,
                    bust = portfolioItem.bust,
                    cup = portfolioItem.cup,
                    waist = portfolioItem.waist,
                    hips = portfolioItem.hips,
                    collar = portfolioItem.collar,
                    suit = portfolioItem.suit,
                    shoe = portfolioItem.shoe,
                    hairColor = portfolioItem.hairColor,
                    eyeColor = portfolioItem.eyeColor,
                    instagram = portfolioItem.instagram,
                    uploadedAt = parseDate(portfolioItem.uploadedAt) ?: Date()
                )
            } ?: emptyList(),
            lastLogin = parseDate(this.lastLogin),
            createdAt = parseDate(this.createdAt) ?: Date(),
            updatedAt = parseDate(this.updatedAt) ?: Date()
        )
    }
    
    // Message conversions
    fun MessageApi.toMessage(): Message {
        // Handle both String and Map formats (LinkedTreeMap from Gson)
        val senderIdString = when (val sender = this.senderId) {
            is String -> {
                Log.d("DataConverter", "senderId is String: $sender")
                sender
            }
            is Map<*, *> -> {
                Log.d("DataConverter", "senderId is Map: $sender")
                val id = sender["_id"] as? String
                Log.d("DataConverter", "Extracted senderId from Map: $id")
                id ?: "unknown"
            }
            is com.google.gson.JsonObject -> {
                Log.d("DataConverter", "senderId is JsonObject: $sender")
                val id = sender.get("_id")?.asString
                Log.d("DataConverter", "Extracted senderId from JsonObject: $id")
                id ?: "unknown"
            }
            null -> {
                Log.d("DataConverter", "senderId is null")
                "unknown"
            }
            else -> {
                Log.d("DataConverter", "senderId is unknown type: ${sender?.javaClass?.simpleName}")
                "unknown"
            }
        }
        
        val receiverIdString = when (val receiver = this.receiverId) {
            is String -> {
                Log.d("DataConverter", "receiverId is String: $receiver")
                receiver
            }
            is Map<*, *> -> {
                Log.d("DataConverter", "receiverId is Map: $receiver")
                val id = receiver["_id"] as? String
                Log.d("DataConverter", "Extracted receiverId from Map: $id")
                id ?: "unknown"
            }
            is com.google.gson.JsonObject -> {
                Log.d("DataConverter", "receiverId is JsonObject: $receiver")
                val id = receiver.get("_id")?.asString
                Log.d("DataConverter", "Extracted receiverId from JsonObject: $id")
                id ?: "unknown"
            }
            null -> {
                Log.d("DataConverter", "receiverId is null")
                "unknown"
            }
            else -> {
                Log.d("DataConverter", "receiverId is unknown type: ${receiver?.javaClass?.simpleName}")
                "unknown"
            }
        }
        
        return Message(
            id = this.id,
            senderId = senderIdString,
            receiverId = receiverIdString,
            content = this.content,
            messageType = when (this.messageType) {
                "text" -> MessageType.TEXT
                "image" -> MessageType.IMAGE
                "file" -> MessageType.FILE
                else -> MessageType.TEXT
            },
            attachmentUrl = this.attachmentUrl,
            imageUrl = this.imageUrl,
            isRead = this.isRead,
            readAt = this.readAt?.let { parseDate(it) },
            isDeleted = this.isDeleted,
            deletedAt = this.deletedAt?.let { parseDate(it) },
            createdAt = parseDate(this.createdAt) ?: Date(),
            updatedAt = parseDate(this.updatedAt) ?: Date()
        )
    }
    
    fun ConversationApi.toConversation(): Conversation {
        return Conversation(
            id = this.id,
            otherUserName = this.otherUser?.displayName ?: "Unknown User",
            otherUserProfileImageUrl = this.otherUser?.profileImageUrl,
            lastMessage = this.lastMessage?.toMessage() ?: com.example.modelingagency.data.model.Message(
                id = "default",
                senderId = "unknown",
                receiverId = null,
                content = "No messages yet",
                messageType = com.example.modelingagency.data.model.MessageType.TEXT,
                createdAt = Date(),
                updatedAt = Date()
            ),
            unreadCount = this.unreadCount,
            updatedAt = this.lastMessage?.createdAt?.let { parseDate(it) } ?: Date()
        )
    }
    
    // Casting conversions
    fun CastingApi.toCasting(): Casting {
        return Casting(
            id = this.id,
            title = this.title,
            description = this.description,
            client = this.client,
            location = this.location,
            date = parseDate(this.date) ?: Date(),
            time = this.time,
            category = when (this.category) {
                "fashion" -> CastingCategory.FASHION
                "commercial" -> CastingCategory.COMMERCIAL
                "editorial" -> CastingCategory.EDITORIAL
                "runway" -> CastingCategory.RUNWAY
                "photoshoot" -> CastingCategory.PHOTOSHOOT
                else -> CastingCategory.OTHER
            },
            requirements = this.requirements?.let { requirements ->
                com.example.modelingagency.data.model.CastingRequirements(
                    ageRange = requirements.ageRange?.let { ageRange ->
                        com.example.modelingagency.data.model.AgeRange(
                            min = ageRange.min,
                            max = ageRange.max
                        )
                    },
                    gender = requirements.gender,
                    height = requirements.height?.let { height ->
                        com.example.modelingagency.data.model.HeightRange(
                            min = height.min,
                            max = height.max
                        )
                    },
                    experience = requirements.experience,
                    specificRequirements = requirements.specificRequirements ?: emptyList()
                )
            },
            compensation = com.example.modelingagency.data.model.Compensation(
                type = when (this.compensation.type) {
                    "paid" -> com.example.modelingagency.data.model.CompensationType.PAID
                    "tfp" -> com.example.modelingagency.data.model.CompensationType.TFP
                    "portfolio" -> com.example.modelingagency.data.model.CompensationType.PORTFOLIO
                    else -> com.example.modelingagency.data.model.CompensationType.PAID
                },
                amount = this.compensation.amount,
                currency = this.compensation.currency
            ),
            images = this.images?.map { image ->
                com.example.modelingagency.data.model.CastingImage(
                    url = image.url,
                    description = image.description,
                    uploadedAt = parseDate(image.uploadedAt) ?: Date()
                )
            } ?: emptyList(),
            status = when (this.status) {
                "active" -> CastingStatus.ACTIVE
                "paused" -> CastingStatus.PAUSED
                "completed" -> CastingStatus.COMPLETED
                "cancelled" -> CastingStatus.CANCELLED
                else -> CastingStatus.ACTIVE
            },
            isFeatured = this.isFeatured,
            createdBy = this.createdBy.toUser(),
            applications = this.applications?.map { application ->
                // Handle userId which can be String or populated object
                val userId = when (application.userId) {
                    is String -> application.userId
                    is Map<*, *> -> application.userId["_id"] as? String ?: ""
                    else -> (application.userId as? com.google.gson.JsonObject)?.get("_id")?.asString ?: ""
                }
                
                com.example.modelingagency.data.model.Application(
                    userId = userId,
                    appliedAt = parseDate(application.appliedAt) ?: Date(),
                    status = when (application.status) {
                        "pending" -> com.example.modelingagency.data.model.ApplicationStatus.PENDING
                        "accepted" -> com.example.modelingagency.data.model.ApplicationStatus.ACCEPTED
                        "rejected" -> com.example.modelingagency.data.model.ApplicationStatus.REJECTED
                        else -> com.example.modelingagency.data.model.ApplicationStatus.PENDING
                    },
                    notes = application.notes
                )
            } ?: emptyList(),
            tags = this.tags ?: emptyList(),
            contactInfo = this.contactInfo?.let { contactInfo ->
                com.example.modelingagency.data.model.ContactInfo(
                    email = contactInfo.email,
                    phone = contactInfo.phone,
                    website = contactInfo.website
                )
            },
            createdAt = parseDate(this.createdAt) ?: Date(),
            updatedAt = parseDate(this.updatedAt) ?: Date()
        )
    }
    
    // Training conversions
    fun TrainingApi.toTraining(): Training {
        return Training(
            id = this.id,
            title = this.title,
            description = this.description,
            instructor = com.example.modelingagency.data.model.Instructor(
                name = this.instructor.name,
                bio = this.instructor.bio,
                experience = this.instructor.experience,
                profileImageUrl = this.instructor.profileImageUrl
            ),
            duration = this.duration,
            durationUnit = when (this.durationUnit) {
                "minutes" -> DurationUnit.MINUTES
                "hours" -> DurationUnit.HOURS
                "days" -> DurationUnit.DAYS
                "weeks" -> DurationUnit.WEEKS
                else -> DurationUnit.HOURS
            },
            level = when (this.level) {
                "beginner" -> TrainingLevel.BEGINNER
                "intermediate" -> TrainingLevel.INTERMEDIATE
                "advanced" -> TrainingLevel.ADVANCED
                else -> TrainingLevel.BEGINNER
            },
            category = when (this.category) {
                "modeling" -> TrainingCategory.MODELING
                "photography" -> TrainingCategory.PHOTOGRAPHY
                "fashion" -> TrainingCategory.FASHION
                "business" -> TrainingCategory.BUSINESS
                "fitness" -> TrainingCategory.FITNESS
                "makeup" -> TrainingCategory.MAKEUP
                else -> TrainingCategory.OTHER
            },
            price = com.example.modelingagency.data.model.Price(
                amount = this.price.amount,
                currency = this.price.currency,
                type = when (this.price.type) {
                    "free" -> com.example.modelingagency.data.model.PriceType.FREE
                    "paid" -> com.example.modelingagency.data.model.PriceType.PAID
                    else -> com.example.modelingagency.data.model.PriceType.PAID
                }
            ),
            schedule = com.example.modelingagency.data.model.TrainingSchedule(
                startDate = parseDate(this.schedule.startDate) ?: Date(),
                endDate = this.schedule.endDate?.let { parseDate(it) },
                timeSlots = this.schedule.timeSlots?.map { timeSlot ->
                    com.example.modelingagency.data.model.TimeSlot(
                        day = timeSlot.day,
                        startTime = timeSlot.startTime,
                        endTime = timeSlot.endTime
                    )
                } ?: emptyList()
            ),
            location = com.example.modelingagency.data.model.TrainingLocation(
                type = when (this.location.type) {
                    "physical" -> com.example.modelingagency.data.model.LocationType.PHYSICAL
                    "online" -> com.example.modelingagency.data.model.LocationType.ONLINE
                    "hybrid" -> com.example.modelingagency.data.model.LocationType.HYBRID
                    else -> com.example.modelingagency.data.model.LocationType.PHYSICAL
                },
                address = this.location.address,
                city = this.location.city,
                state = this.location.state,
                country = this.location.country,
                onlineLink = this.location.onlineLink,
                meetingId = this.location.meetingId
            ),
            maxParticipants = this.maxParticipants,
            requirements = this.requirements?.let { requirements ->
                com.example.modelingagency.data.model.TrainingRequirements(
                    ageRange = requirements.ageRange?.let { ageRange ->
                        com.example.modelingagency.data.model.AgeRange(
                            min = ageRange.min,
                            max = ageRange.max
                        )
                    },
                    experience = requirements.experience,
                    equipment = requirements.equipment ?: emptyList(),
                    prerequisites = requirements.prerequisites ?: emptyList()
                )
            },
            curriculum = this.curriculum?.map { curriculumItem ->
                com.example.modelingagency.data.model.CurriculumItem(
                    module = curriculumItem.module,
                    topics = curriculumItem.topics,
                    duration = curriculumItem.duration,
                    description = curriculumItem.description
                )
            } ?: emptyList(),
            images = this.images?.map { image ->
                com.example.modelingagency.data.model.TrainingImage(
                    url = image.url,
                    description = image.description,
                    uploadedAt = parseDate(image.uploadedAt) ?: Date()
                )
            } ?: emptyList(),
            status = when (this.status) {
                "draft" -> TrainingStatus.DRAFT
                "published" -> TrainingStatus.PUBLISHED
                "archived" -> TrainingStatus.ARCHIVED
                "cancelled" -> TrainingStatus.CANCELLED
                else -> TrainingStatus.DRAFT
            },
            isFeatured = this.isFeatured,
            createdBy = this.createdBy.toUser(),
            enrolledUsers = this.enrolledUsers?.map { enrollment ->
                // Handle userId which can be String or populated object
                val userId = when (enrollment.userId) {
                    is String -> enrollment.userId
                    is Map<*, *> -> enrollment.userId["_id"] as? String ?: ""
                    else -> (enrollment.userId as? com.google.gson.JsonObject)?.get("_id")?.asString ?: ""
                }
                
                com.example.modelingagency.data.model.Enrollment(
                    userId = userId,
                    enrolledAt = parseDate(enrollment.enrolledAt) ?: Date(),
                    status = when (enrollment.status) {
                        "enrolled" -> com.example.modelingagency.data.model.EnrollmentStatus.ENROLLED
                        "completed" -> com.example.modelingagency.data.model.EnrollmentStatus.COMPLETED
                        "dropped" -> com.example.modelingagency.data.model.EnrollmentStatus.DROPPED
                        else -> com.example.modelingagency.data.model.EnrollmentStatus.ENROLLED
                    },
                    progress = enrollment.progress,
                    completionDate = enrollment.completionDate?.let { parseDate(it) },
                    certificateUrl = enrollment.certificateUrl
                )
            } ?: emptyList(),
            reviews = this.reviews?.map { review ->
                com.example.modelingagency.data.model.Review(
                    userId = review.userId,
                    rating = review.rating,
                    comment = review.comment,
                    createdAt = parseDate(review.createdAt) ?: Date()
                )
            } ?: emptyList(),
            tags = this.tags ?: emptyList(),
            materials = this.materials?.map { material ->
                com.example.modelingagency.data.model.Material(
                    name = material.name,
                    type = material.type,
                    url = material.url,
                    description = material.description
                )
            } ?: emptyList(),
            createdAt = parseDate(this.createdAt) ?: Date(),
            updatedAt = parseDate(this.updatedAt) ?: Date()
        )
    }
    
    // Helper function to parse date strings
    private fun parseDate(dateString: String): Date? {
        return try {
            dateFormat.get()?.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }
}
