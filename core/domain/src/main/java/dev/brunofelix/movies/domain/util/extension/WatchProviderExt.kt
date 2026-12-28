package dev.brunofelix.movies.domain.util.extension

import dev.brunofelix.movies.domain.model.WatchProvider

/** Store a service is resold through, which TMDB lists as its own provider. */
private val CHANNEL_SUFFIX = Regex(
    pattern = """\s+(Amazon|Apple TV|Roku Premium|Prime Video|YouTube|Google Play)\s+Channels?$""",
    option = RegexOption.IGNORE_CASE
)

/** Plan of a service: "(No Ads)", "Standard with Ads", "with Showtime", "Kids", "Premium". */
private val PLAN_SUFFIX = Regex(
    pattern = """\s*\(.*\)$|\s+(Standard\s+|Basic\s+)?with\s+.+$|\s+(Kids|Premium Plus|Premium|Essential)$""",
    option = RegexOption.IGNORE_CASE
)

/** "Paramount Plus" and "Paramount+" spell the same service. */
private val PLUS_SUFFIX = Regex("""(\s*\+|\s+plus)$""", RegexOption.IGNORE_CASE)

/**
 * Name of the service, without the store or plan it is sold through:
 * "Apple TV Amazon Channel" is "Apple TV" and "Netflix Standard with Ads" is "Netflix".
 */
fun WatchProvider.serviceName(): String {
    var current = name.trim()
    while (true) {
        val stripped = current.replace(CHANNEL_SUFFIX, "").replace(PLAN_SUFFIX, "").trim()
        if (stripped == current || stripped.isEmpty()) return current
        current = stripped
    }
}

/**
 * Whether both providers are the same service, ignoring the store, the plan, case, spacing and
 * "Plus" written as "+".
 */
fun WatchProvider.isSameServiceAs(other: WatchProvider): Boolean = serviceKey() == other.serviceKey()

/**
 * Collapses the providers that are the same service into one, keeping the order of the first
 * of each. A service is shown through its own provider ("Apple TV" rather than "Apple TV Amazon
 * Channel") when it is in the list, otherwise through its first variant renamed to the service.
 */
fun List<WatchProvider>.mergeVariants(): List<WatchProvider> {
    return groupBy { it.serviceKey() }.values.map { variants ->
        variants.firstOrNull { it.serviceName() == it.name.trim() }
            ?: variants.first().let { it.copy(name = it.serviceName()) }
    }
}

private fun WatchProvider.serviceKey(): String {
    return serviceName().replace(PLUS_SUFFIX, "").lowercase().filter { it.isLetterOrDigit() }
}
