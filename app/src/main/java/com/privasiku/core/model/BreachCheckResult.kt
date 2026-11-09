package com.privasiku.core.model

/**
 * Result of the Zero-Knowledge k-Anonymity breach check
 */
data class BreachCheckResult(
    val queryInputType: QueryType,
    val sha1Prefix: String,
    val sha1SuffixMasked: String,
    val isPwned: Boolean,
    val breachCount: Long,
    val compromisedCategories: List<String>,
    val educationalAdvice: String,
    val queryTimestamp: Long = System.currentTimeMillis()
)

enum class QueryType {
    PASSWORD,
    EMAIL
}
