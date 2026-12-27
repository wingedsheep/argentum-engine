package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.text.replaceWords
import kotlinx.serialization.Serializable

/**
 * The "**except** …" half of a copy effect (CR 707.9) — the modifications a copy effect may specify
 * on top of the copiable values it copies.
 *
 * One vocabulary shared across the copy paths that can carry characteristic exceptions, rather than
 * a different ad-hoc set of riders per effect. The engine applies it in exactly one place
 * (`rules-engine/.../handlers/effects/copy/CopyExceptionApplier.kt`), so "except it's a legendary
 * Human Villain creature in addition to its other types" means the same thing whether the copy
 * lands on an existing permanent ([EachPermanentBecomesCopyOfTargetEffect]), mints a token from a
 * target or from the ability's own source ([CreateTokenCopyOfTargetEffect] /
 * [CreateTokenCopyOfSourceEffect]), or enters as a copy (`EntersAsCopy`, Clone/Sakashima).
 *
 * Every one of those effects takes a `CopyExceptions` directly, so a new exception added here is
 * immediately expressible on all of them. The two token effects additionally keep their historical
 * flat riders (`addedSupertypes`, `overridePower`, `addCardTypes`, …) because ~20 card definitions
 * and their serialized shape depend on them; those riders are folded into this type via [over], and
 * are frozen — **a new copy exception goes here, never onto another flat rider.**
 *
 * Everything here is a *copiable* value (CR 707.2): anything that later copies the copy sees these
 * modifications too. Riders that are **not** characteristics — "it enters
 * tapped", "it enters with a +1/+1 counter" — deliberately stay on the individual effects.
 *
 * Add/override pairs follow Magic's own templating, which the rules make load-bearing: a stated
 * card type or subtype *replaces* by default (CR 205.1a) — [overrideCardTypes] /
 * [overrideSubtypes] / [overrideColors] — unless the clause says "**in addition to** its other
 * types" or "still a [type]", which retains the prior types (CR 205.1b) — [addedCardTypes] /
 * [addedSubtypes] / [addedColors]. A real card only prints one of the two on a given
 * characteristic; when both are set anyway the override wins and the addition is ignored, on every
 * axis alike.
 *
 * @property nameOverride "except its name is …" — the copy keeps this name instead of the copied
 *   object's (Absorbing Man, Taskmaster, Sakashima). The name is a copiable value, so the legend
 *   rule and every name-matching effect see the override.
 * @property addedKeywords Keywords the copy has *in addition* to the ones it copied — "except it
 *   has flying" (Likeness Looter), "and he has vigilance" (Absorbing Man).
 * @property addedSupertypes Supertypes unioned onto the copied type line — "except it's legendary"
 *   (Adagia, Windswept Bastion).
 * @property removedSupertypes Supertypes stripped from the copied type line — "except it isn't
 *   legendary" (Shuri, Wakandan Inventor; Impostor Syndrome). Without this direction the copy of a
 *   legendary permanent is binned by the legend rule (CR 704.5j) the moment it resolves. Applied
 *   after [addedSupertypes], so a supertype named in both is removed.
 * @property addedCardTypes Card types unioned onto the copied type line — "except he's a … creature
 *   **in addition to** his other types" (Absorbing Man copying a land stays a land and becomes a
 *   creature as well).
 * @property overrideCardTypes Card types that *replace* the copied ones — "it's a Food artifact …
 *   and it loses all other card types" (Shelob, Child of Ungoliant). Note that dropping CREATURE
 *   this way means the copy is no longer a creature and copies no P/T meaning.
 * @property addedSubtypes Subtypes unioned onto the copied type line — "a 3/3 Golem artifact
 *   creature in addition to its other types" (Nexus of Becoming).
 * @property overrideSubtypes Subtypes that *replace* the copied ones — "a 5/5 black Demon"
 *   (Ardyn, the Usurper).
 * @property addedColors Colors unioned onto the copied colors — "a 1/1 red Balloon creature in
 *   addition to its other colors and types" (The Jolly Balloon Man).
 * @property overrideColors Colors that *replace* the copied ones (Ardyn, the Usurper's black).
 * @property powerOverride Replaces the copied base power — the "he's a 4/4" half of a copy
 *   exception. Applied even when the copied object had no P/T at all (Absorbing Man copying a
 *   land), in which case base P/T are created from scratch.
 * @property toughnessOverride Replaces the copied base toughness.
 * @property retainPowerToughness "except its power and toughness are equal to this creature's power
 *   and toughness" (Hulking Metamorph) — the copy keeps the *copying* object's own pre-copy base P/T
 *   instead of the copied one, the P/T twin of [retainColors]. Reads the copier's current copiable
 *   P/T, so a prototyped copier (CR 718.3b) keeps its prototype size. Only meaningful on a path with
 *   a copier — an existing permanent becoming a copy, or a permanent entering as one; a minted token
 *   has no prior self, so there it leaves the copied P/T alone. Can't combine with a stated
 *   [powerOverride] / [toughnessOverride].
 * @property noManaCost "except it … has no mana cost" — the copy has no mana cost and so mana
 *   value 0 (Embalm / Eternalize, CR 702.128a).
 * @property startingLoyalty "except its starting loyalty is N" (Jace, Mirror Mage) — the copy enters
 *   with N loyalty counters instead of the copied planeswalker's printed loyalty (CR 306.5b). A
 *   copiable value, so a later copy of the copy starts at N too. Ignored by copies that aren't
 *   planeswalkers; on a permanent that is already on the battlefield it changes nothing, since
 *   starting loyalty is only read as the permanent enters.
 * @property addedNumericKeywords Numeric keywords the copy has *in addition* to the ones it copied —
 *   "except it's 1/1 and it has toxic 1" (Kinzu of the Bleak Coven). Kept apart from
 *   [addedKeywords] because the N is part of the ability; instances stack with the copied ones
 *   (toxic 2 copied + toxic 1 added is a total of toxic 3, CR 702.164b).
 * @property conditional Exceptions that apply only when the copy — its copiable type line with
 *   every unconditional exception above applied — has a given card type: "and, if it's a
 *   creature, … has changeling" (Moritte of the Frost). Read against copiable values, not the copied
 *   object's current characteristics, so copying a land animated by a non-copy effect gives a
 *   noncreature copy without the conditional exceptions (Moritte's ruling).
 */
@Serializable
data class CopyExceptions(
    val nameOverride: String? = null,
    val addedKeywords: Set<Keyword> = emptySet(),
    val addedSupertypes: Set<Supertype> = emptySet(),
    val removedSupertypes: Set<Supertype> = emptySet(),
    val addedCardTypes: Set<CardType> = emptySet(),
    val overrideCardTypes: Set<CardType>? = null,
    val addedSubtypes: Set<Subtype> = emptySet(),
    val overrideSubtypes: Set<Subtype>? = null,
    val addedColors: Set<Color> = emptySet(),
    val overrideColors: Set<Color>? = null,
    /** Do not copy color; keep the copying object's pre-copy copiable colors. */
    val retainColors: Boolean = false,
    val powerOverride: Int? = null,
    val toughnessOverride: Int? = null,
    val retainPowerToughness: Boolean = false,
    val noManaCost: Boolean = false,
    val startingLoyalty: Int? = null,
    val addedNumericKeywords: List<com.wingedsheep.sdk.scripting.KeywordAbility.Numeric> = emptyList(),
    /** Add the frozen resolving trigger as copiable rules text; no-op outside a triggered ability. */
    val retainResolvingTriggeredAbility: Boolean = false,
    /** Abilities added as copiable rules text, including multiple identical instances. */
    val addedTriggeredAbilities: List<com.wingedsheep.sdk.scripting.TriggeredAbility> = emptyList(),
    val addedStaticAbilities: List<com.wingedsheep.sdk.scripting.StaticAbility> = emptyList(),
    /**
     * Activated abilities added as copiable rules text — "except it has '{X}: This creature has base
     * power and toughness X/X'" (Gigantoplasm). Like [addedTriggeredAbilities] they are copiable
     * values (CR 707.9a), so a later copy of the copy has them too. Non-mana abilities activated
     * from the battlefield only: the mana-ability readers (solver, mana enumerator) look at the
     * printed script, so a mana ability here would be offered nowhere — rejected up front instead.
     */
    val addedActivatedAbilities: List<com.wingedsheep.sdk.scripting.ActivatedAbility> = emptyList(),
    val conditional: List<IfCardType> = emptyList(),
    /** Copiable keyword exceptions such as Mirage Phalanx's loss of soulbond. */
    val removedKeywords: Set<Keyword> = emptySet(),
    /** "Except it has [keyword] if that creature doesn't have [keyword]". */
    val numericKeywordsIfAbsent: List<com.wingedsheep.sdk.scripting.KeywordAbility.Numeric> = emptyList(),
) {
    /**
     * "if it's a [cardType], [exceptions]" — one [CopyExceptions.conditional] clause. Its
     * [exceptions] are characteristic changes only: no nested conditions, and no numeric keywords
     * (those are stamped outside the copied card component, before the copy's type is known).
     */
    @Serializable
    data class IfCardType(val cardType: CardType, val exceptions: CopyExceptions) : TextReplaceable<IfCardType> {
        override fun applyTextReplacement(replacer: TextReplacer): IfCardType {
            val rewritten = exceptions.applyTextReplacement(replacer)
            return if (rewritten === exceptions) this else copy(exceptions = rewritten)
        }

        init {
            require(exceptions.conditional.isEmpty() && exceptions.addedNumericKeywords.isEmpty() &&
                !exceptions.retainResolvingTriggeredAbility) {
                "CopyExceptions.IfCardType can't nest conditions, add numeric keywords or retain the resolving trigger"
            }
        }
    }

    init {
        require(!retainColors || (overrideColors == null && addedColors.isEmpty())) {
            "CopyExceptions.retainColors cannot combine with color additions or overrides"
        }
        require(!retainPowerToughness || (powerOverride == null && toughnessOverride == null)) {
            "CopyExceptions.retainPowerToughness cannot combine with a power/toughness override"
        }
        require(startingLoyalty == null || startingLoyalty >= 0) {
            "CopyExceptions.startingLoyalty can't be negative"
        }
        require(addedActivatedAbilities.none { it.isManaAbility }) {
            "CopyExceptions.addedActivatedAbilities can't carry a mana ability"
        }
        require(addedActivatedAbilities.all { it.activateFromZone == com.wingedsheep.sdk.core.Zone.BATTLEFIELD }) {
            "CopyExceptions.addedActivatedAbilities must be activated from the battlefield"
        }
    }

    /** True when nothing is modified — a plain copy with no "except" clause. */
    val isEmpty: Boolean get() = this == None

    /**
     * This value layered on top of [base], with `this` winning wherever the two disagree.
     *
     * The one rule for an effect that carries both a `CopyExceptions` field and older flat riders
     * ([CreateTokenCopyOfTargetEffect], [CreateTokenCopyOfSourceEffect]): the riders are projected
     * into a `CopyExceptions` and passed here as [base], so the modern field can express anything
     * the riders can't without either of them silently dropping the other. Additive axes union;
     * replacing axes and the single-valued ones take `this` when set and fall through to [base]
     * otherwise; [noManaCost] is a claim either side can make.
     *
     * `None.over(base) == base` exactly, so an effect that only uses the legacy riders is
     * bit-for-bit unchanged.
     */
    fun over(base: CopyExceptions): CopyExceptions {
        if (isEmpty) return base
        if (base.isEmpty) return this
        return CopyExceptions(
            nameOverride = nameOverride ?: base.nameOverride,
            addedKeywords = (base.addedKeywords + addedKeywords) - removedKeywords,
            removedKeywords = (base.removedKeywords - addedKeywords) + removedKeywords,
            addedSupertypes = base.addedSupertypes + addedSupertypes,
            removedSupertypes = base.removedSupertypes + removedSupertypes,
            addedCardTypes = base.addedCardTypes + addedCardTypes,
            overrideCardTypes = overrideCardTypes ?: base.overrideCardTypes,
            addedSubtypes = base.addedSubtypes + addedSubtypes,
            overrideSubtypes = overrideSubtypes ?: base.overrideSubtypes,
            addedColors = if (retainColors) emptySet() else base.addedColors + addedColors,
            overrideColors = if (retainColors) null else overrideColors ?: base.overrideColors,
            retainColors = retainColors || (base.retainColors && overrideColors == null && addedColors.isEmpty()),
            powerOverride = if (retainPowerToughness) null else powerOverride ?: base.powerOverride,
            toughnessOverride = if (retainPowerToughness) null else toughnessOverride ?: base.toughnessOverride,
            retainPowerToughness = retainPowerToughness ||
                (base.retainPowerToughness && powerOverride == null && toughnessOverride == null),
            noManaCost = noManaCost || base.noManaCost,
            startingLoyalty = startingLoyalty ?: base.startingLoyalty,
            addedNumericKeywords = base.addedNumericKeywords + addedNumericKeywords,
            numericKeywordsIfAbsent = base.numericKeywordsIfAbsent + numericKeywordsIfAbsent,
            retainResolvingTriggeredAbility = base.retainResolvingTriggeredAbility || retainResolvingTriggeredAbility,
            addedTriggeredAbilities = base.addedTriggeredAbilities + addedTriggeredAbilities,
            addedStaticAbilities = base.addedStaticAbilities + addedStaticAbilities,
            addedActivatedAbilities = base.addedActivatedAbilities + addedActivatedAbilities,
            conditional = base.conditional + conditional,
        )
    }

    /** Text changes affect the added rules text before the copy is made. */
    fun applyTextReplacement(replacer: TextReplacer): CopyExceptions {
        if (isEmpty) return this
        val colors = addedColors.replaceColorWords(replacer)
        val overrides = overrideColors?.replaceColorWords(replacer)
        val triggered = addedTriggeredAbilities.applyTextReplacement(replacer)
        val statics = addedStaticAbilities.applyTextReplacement(replacer)
        val activated = addedActivatedAbilities.applyTextReplacement(replacer)
        val conditions = conditional.applyTextReplacement(replacer)
        val types = addedSubtypes.mapTo(linkedSetOf(), replacer::replaceSubtype)
        val typeOverrides = overrideSubtypes?.mapTo(linkedSetOf(), replacer::replaceSubtype)
        val numeric = addedNumericKeywords.map { it.applyTextReplacement(replacer) }
        val numericIfAbsent = numericKeywordsIfAbsent.map { it.applyTextReplacement(replacer) }
        val keywords = addedKeywords.replaceWords(replacer)
        val lostKeywords = removedKeywords.replaceWords(replacer)
        return if (colors == addedColors && overrides == overrideColors &&
            types == addedSubtypes && typeOverrides == overrideSubtypes &&
            numeric == addedNumericKeywords && numericIfAbsent == numericKeywordsIfAbsent &&
            triggered === addedTriggeredAbilities && statics === addedStaticAbilities && activated === addedActivatedAbilities &&
            conditions === conditional && keywords === addedKeywords && lostKeywords === removedKeywords) this
        else copy(addedKeywords = keywords, removedKeywords = lostKeywords, addedColors = colors, overrideColors = overrides, addedSubtypes = types, overrideSubtypes = typeOverrides,
            addedNumericKeywords = numeric, numericKeywordsIfAbsent = numericIfAbsent,
            addedStaticAbilities = statics, addedTriggeredAbilities = triggered, addedActivatedAbilities = activated, conditional = conditions)
    }

    /**
     * The "except …" clause fragments, in printed order, for rendering an effect's description.
     * Joined by the caller (normally with " and "), so an effect can splice them into its own
     * sentence. Empty when [isEmpty].
     */
    fun clauses(): List<String> = buildList {
        if (retainColors) add("it doesn't copy that creature's color")
        if (nameOverride != null) add("its name is $nameOverride")
        if (powerOverride != null || toughnessOverride != null) {
            add("it's ${powerOverride ?: "*"}/${toughnessOverride ?: "*"}")
        }
        if (retainPowerToughness) add("its power and toughness are equal to this creature's power and toughness")
        overrideColors?.let { add("it's ${it.joinToString(" ") { c -> c.displayName.lowercase() }}") }
        if (addedColors.isNotEmpty()) {
            add(
                "it's ${addedColors.joinToString(" ") { c -> c.displayName.lowercase() }} " +
                    "in addition to its other colors"
            )
        }
        if (overrideCardTypes != null || overrideSubtypes != null) {
            // A clause that states a whole type line replaces: "it's a 5/5 black Demon". An axis
            // with no override of its own still renders its addition, which is what resolves.
            val cardTypes = overrideCardTypes ?: addedCardTypes
            val subtypes = overrideSubtypes ?: addedSubtypes
            typeWords(addedSupertypes, cardTypes, subtypes)?.let { words ->
                add("it's ${withArticle(words, isNounPhrase = cardTypes.isNotEmpty() || subtypes.isNotEmpty())}")
            }
        } else {
            typeWords(addedSupertypes, addedCardTypes, addedSubtypes)?.let { words ->
                // Supertypes alone read as a bare statement ("except it's legendary"); anything
                // that touches card types or subtypes is a noun phrase and carries both an article
                // and the "in addition" tail.
                if (addedCardTypes.isEmpty() && addedSubtypes.isEmpty()) add("it's $words")
                else add("it's ${withArticle(words, isNounPhrase = true)} in addition to its other types")
            }
        }
        if (removedSupertypes.isNotEmpty()) {
            add("it isn't ${removedSupertypes.joinToString(" or ") { it.displayName.lowercase() }}")
        }
        if (removedKeywords.isNotEmpty()) {
            add("it loses ${removedKeywords.joinToString(", ") { it.name.lowercase().replace('_', ' ') }}")
        }
        if (addedKeywords.isNotEmpty()) {
            add("it has ${addedKeywords.joinToString(", ") { it.name.lowercase().replace('_', ' ') }}")
        }
        for (numeric in numericKeywordsIfAbsent) {
            val keyword = numeric.keyword.displayName.lowercase()
            add("it has $keyword ${numeric.n} if it doesn't have $keyword")
        }
        for (numeric in addedNumericKeywords) add("it has ${numeric.keyword.displayName.lowercase()} ${numeric.n}")
        if (noManaCost) add("it has no mana cost")
        if (retainResolvingTriggeredAbility) add("it has this ability")
        for (ability in addedStaticAbilities) add("it has \"${ability.description}\"")
        for (ability in addedTriggeredAbilities) add("it has \"${ability.description}\"")
        for (ability in addedActivatedAbilities) add("it has \"${ability.description}\"")
        for (clause in conditional) {
            val type = clause.cardType.displayName.lowercase()
            val article = if (type.first() in "aeiou") "an" else "a"
            val then = clause.exceptions.clauses()
            if (then.isNotEmpty()) add("if it's $article $type, ${then.joinToString(" and ")}")
        }
    }

    /**
     * "a legendary Human Villain creature" / "an artifact creature" — the indefinite article Magic's
     * own templating puts in front of a stated type line. Only a noun phrase gets one: a clause that
     * names nothing but supertypes reads "except it's legendary", not "except it's a legendary".
     */
    private fun withArticle(words: String, isNounPhrase: Boolean): String =
        if (!isNounPhrase) words
        else if (words.first().lowercaseChar() in "aeiou") "an $words" else "a $words"

    private fun typeWords(
        supertypes: Set<Supertype>,
        cardTypes: Set<CardType>?,
        subtypes: Set<Subtype>?,
    ): String? {
        val words = supertypes.map { it.displayName.lowercase() } +
            (subtypes ?: emptySet()).map { it.value } +
            (cardTypes ?: emptySet()).map { it.displayName.lowercase() }
        return if (words.isEmpty()) null else words.joinToString(" ")
    }

    companion object {
        /** A plain copy — no "except" clause at all. */
        val None = CopyExceptions()
    }
}
