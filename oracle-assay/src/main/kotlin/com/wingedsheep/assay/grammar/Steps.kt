package com.wingedsheep.assay.grammar

import com.wingedsheep.assay.normalize.Normalizer
import com.wingedsheep.assay.syntax.Phrase
import com.wingedsheep.assay.syntax.alternate
import com.wingedsheep.assay.syntax.bind
import com.wingedsheep.assay.syntax.constant
import com.wingedsheep.assay.syntax.oneOf
import com.wingedsheep.assay.syntax.phrase
import com.wingedsheep.assay.syntax.separated
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions as SdkConditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.ChooseNumberThenEffect
import com.wingedsheep.sdk.scripting.effects.ChangeColorEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.FlipCoinEffect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.ForEachPlayerEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.ForceSacrificeEffect
import com.wingedsheep.sdk.scripting.effects.PayManaCostEffect
import com.wingedsheep.sdk.scripting.effects.RedirectDamageFromChosenSourceEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ForEachTargetEffect
import com.wingedsheep.sdk.scripting.effects.GainLifeEffect
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.effects.RegenerateEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeEffect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.SetBaseStatsEffect
import com.wingedsheep.sdk.scripting.effects.SetCreatureSubtypesEffect
import com.wingedsheep.sdk.scripting.effects.PlayAdditionalLandsEffect
import com.wingedsheep.sdk.scripting.effects.ScryEffect
import com.wingedsheep.sdk.scripting.effects.SurveilEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapEffect
import com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetCreatureOrPlaneswalker
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * The steps a spell performs — the pipeline family, and the rules that produce a `CardScript`
 * rather than a keyword.
 *
 * Each rule targets `mtg-sdk` through its companion facade ([Effects], `Patterns`) rather than a raw
 * constructor, matching the discipline `FacadeBoundaryTest` enforces for cards. A rule's `match`
 * half necessarily destructures the concrete effect class, since that is the only way to read a
 * model back; the asymmetry is inherent to a bidirectional rule and is why `build` going through the
 * facade matters — it is the half that would otherwise drift from how cards are written.
 *
 * ## A clause, a sentence, and a line
 *
 * The unit the rules below are written in is the **clause** — the verb phrase with no full stop on
 * it. A [sentence] is a clause plus its stop, and a [step] is either one sentence or a [sequence] of
 * them. That three-way split is what lets a card printing two sentences on one line
 * ("Target creature gets +1/+3 until end of turn. Untap that creature.") reuse the ordinary effect
 * vocabulary twice instead of needing a second, capitalized copy of every verb: a full stop is a
 * sentence start, which [com.wingedsheep.assay.syntax.SentenceCase] owns, so every template here is
 * written mid-sentence exactly as the keyword rules spell themselves "flying" rather than "Flying".
 *
 * Everything outside this file slots [step], so a trigger, an activated ability and a spell line all
 * gained sequences at once and none of them had to be told.
 *
 * ## Singular and plural are separate rules
 *
 * "Draw a card." and "Draw two cards." differ in the article *and* the noun, so one template cannot
 * spell both. They are therefore two rules over disjoint counts — [Cardinals.word] starts at two and
 * the singular rule is the only one that builds 1 — which keeps exactly one printed form per model
 * and leaves nothing for the printer to choose. Overlapping them would be an ambiguity hard error on
 * every draw card in the corpus, which is the grammar telling the truth about a bad factoring.
 */
object Steps {

    // ---------------------------------------------------------------------------------------
    // Stat changes — declared first: rules below and in [SelfSteps] slot them while this object
    // is still initializing, and a later declaration would read as null.
    // ---------------------------------------------------------------------------------------

    /**
     * What a creature's power and toughness do for the rest of the turn, as one axis of every
     * "{subject} gets {mod} until end of turn" shape: "Target creature **gets +3/+3** until end of
     * turn." and "Target creature **has base power and toughness 4/4** until end of turn." (Square
     * Up, Multiply by Zero, Water Wings) are one sentence with a different verb phrase, and the
     * second is `Effects.SetBasePowerAndToughness` where the first is `Effects.ModifyStats`. Both
     * facades default to `Duration.EndOfTurn`, which is why the duration stays the template's.
     *
     * A row of a shared layer rather than a copy of each rule, because every rider the pump takes —
     * the quantifier, the fronted duration, "and gains {kws}", the self and anaphor subjects — is
     * one Oracle prints on the base-P/T sentence too. The [pump] row keeps its rules' old names, so
     * an ambiguity diagnostic or a test that names one still finds it.
     *
     * @property singular the verb phrase after a singular subject, with `{mod}` for the slot.
     * @property plural the same after "each" ("each get +1/+1", "each have base power …").
     */
    internal class StatChange(
        val tag: String,
        val singular: String,
        val plural: String,
        val leaf: Phrase<Pair<Int, Int>>,
        val effect: (Pair<Int, Int>, EffectTarget) -> Effect,
        val read: (Effect?) -> Pair<Int, Int>?,
    )

    internal val pump = StatChange(
        tag = "",
        singular = "gets {mod}",
        plural = "each get {mod}",
        leaf = Primitives.statModifiers,
        effect = { (power, toughness), target -> Effects.ModifyStats(power, toughness, target) },
        read = ::fixedModifiers,
    )

    internal val setBaseStats = StatChange(
        tag = " (base power and toughness)",
        singular = "has base power and toughness {mod}",
        plural = "each have base power and toughness {mod}",
        leaf = Primitives.basePowerToughness,
        effect = { (power, toughness), target -> Effects.SetBasePowerAndToughness(power, toughness, target) },
        read = ::fixedBaseStats,
    )

    internal val statChanges = listOf(pump, setBaseStats)

    // ---------------------------------------------------------------------------------------
    // Draw
    // ---------------------------------------------------------------------------------------

    /**
     * The draws — "Draw a card.", "You draw three cards…", "Target opponent draws a card."
     *
     * One effect with two variables, the count and who draws, and English spells the second as the
     * sentence's **subject**. That makes it a template per subject rather than a slot, for
     * [lifeChanges]' reason twice over: the recipient is an `EffectTarget` on the effect *and* a
     * `TargetRequirement` beside it, and `TargetPlayer` and `TargetOpponent` are distinct
     * requirements rather than a narrowing of one. [Hand.discard] is the same shape solved the same
     * way.
     *
     * @param count null slots the numeral through [Cardinals.word]; a number fixes it, which is what
     *   lets the singular ("a card") and the plural ("{n} cards") be separate printed sentences.
     * @param youSpelled the same sentence with its subject printed — see [youDrawn].
     */
    private fun draw(
        template: String,
        name: String,
        count: Int?,
        target: EffectTarget,
        requirements: List<TargetRequirement>,
        youSpelled: Pair<String, String>? = null,
    ): Phrase<CardScript> {
        fun scriptFor(cards: Int) = CardScript(
            spellEffect = Effects.DrawCards(cards, target),
            targetRequirements = requirements,
        )
        return phrase(template, name = name) {
            if (count == null) slot("n", Cardinals.word)
            build { bindings -> scriptFor(count ?: bindings.int("n")) }
            match { script ->
                val cards = count ?: drawCount(script) ?: return@match null
                // The singular is the fixed row's to print, and anything Cardinals cannot spell as a
                // word has no surface form here at all. Refusing both is what keeps printing
                // total-or-null rather than total-or-wrong.
                if (count == null && (cards < 2 || !Cardinals.spellable(cards))) return@match null
                if (script != scriptFor(cards)) return@match null
                if (count == null) bind("n" to cards) else bind()
            }
            youSpelled?.let { (surface, alternateName) -> alsoSpelled(surface, alternateName) }
        }
    }

    /**
     * "**You** draw three cards and you lose 3 life." — the controller's draw with its subject said.
     *
     * The bare imperative already means the controller, so the subject adds nothing to the model and
     * cannot be canonical: "Draw two cards." is what the corpus overwhelmingly prints. Oracle says
     * "you" when the sentence carries a *second* clause it has to contrast against — Ancient Craving
     * and Ambition's Cost both pair it with "and you lose 3 life" — so it is a printed-shape fact
     * and belongs on the same row as an [com.wingedsheep.assay.syntax.PhraseBuilder.alsoSpelled],
     * sharing that row's reader and never printing. Exactly [mayWrap]'s argument for the "may"
     * contraction, one step out: a subject the model has no room for is a spelling, not a rule.
     *
     * The line therefore comes back as `Draw three cards. You lose 3 life.` — a
     * [com.wingedsheep.assay.gate.LineVerdict.VARIANT], which says the reading was right and only
     * the spelling moved.
     */
    private val drawOne: Phrase<CardScript> = draw(
        "draw a card", "draw a card",
        count = 1, target = EffectTarget.Controller, requirements = emptyList(),
        youSpelled = "you draw a card" to "you draw a card",
    )

    private val drawMany: Phrase<CardScript> = draw(
        "draw {n} cards", "draw cards",
        count = null, target = EffectTarget.Controller, requirements = emptyList(),
        youSpelled = "you draw {n} cards" to "you draw cards",
    )

    /**
     * "You draw a card **and lose 1 life**." — Night's Whisper, Moonglove Extractor, and the "drain a
     * card" payoffs: the draw of [drawOne]/[drawMany] with a life loss whose subject English elides.
     *
     * The elided subject is why this is a rule and not a fourth join of [tailsOf]: "lose 1 life"
     * means *you* only because the clause before it said "you", and a bare tail cannot see that
     * clause. Oracle prints the same ellipsis after plural subjects — "any number of target players
     * each mill a card and lose 1 life" (Tinybones Joins Up), "you and the attacking player each
     * draw a card and lose 1 life" (Karazikar) — where the loser is someone else, so a subjectless
     * tail would read those wrong the day their first clause parsed. Spelling the subject into the
     * template keeps the ellipsis exactly as wide as the sentences that license it.
     *
     * The model is the plain sequence the full-stop spelling ("Draw a card. You lose 1 life.")
     * builds, so the rules are `alternate`s: the run of two clauses is the one printer, and these
     * lines come back as a [com.wingedsheep.assay.gate.LineVerdict.VARIANT].
     */
    private val drawAndLoseLife: List<Phrase<CardScript>> = run {
        fun scriptFor(cards: Int, life: Int) = CardScript(
            spellEffect = Effects.DrawCards(cards) then Effects.LoseLife(life, EffectTarget.Controller)
        )

        /** The draw count and the life lost, when [script] is exactly this sentence's sequence. */
        fun read(script: CardScript): Pair<Int, Int>? {
            val effects = (script.spellEffect as? CompositeEffect)?.effects ?: return null
            val cards = drawCount(CardScript(spellEffect = effects.firstOrNull())) ?: return null
            val life = ((effects.getOrNull(1) as? LoseLifeEffect)?.amount as? DynamicAmount.Fixed)?.amount
                ?: return null
            return (cards to life).takeIf { script == scriptFor(cards, life) }
        }

        listOf(
            alternate(phrase("you draw a card and lose {n} life", name = "draw a card and lose life") {
                slot("n", Primitives.cardinal)
                build { scriptFor(1, it.int("n")) }
                match { script ->
                    val (cards, life) = read(script) ?: return@match null
                    if (cards != 1) return@match null
                    bind("n" to life)
                }
            }),
            alternate(phrase("you draw {k} cards and lose {n} life", name = "draw cards and lose life") {
                slot("k", Cardinals.word)
                slot("n", Primitives.cardinal)
                build { scriptFor(it.int("k"), it.int("n")) }
                match { script ->
                    val (cards, life) = read(script) ?: return@match null
                    if (cards < 2 || !Cardinals.spellable(cards)) return@match null
                    bind("k" to cards, "n" to life)
                }
            }),
        )
    }

    private val targetPlayerDrawsOne: Phrase<CardScript> = draw(
        "target player draws a card", "target player draws a card",
        count = 1, target = Targets.bound(), requirements = listOf(Targets.player()),
    )

    private val targetPlayerDrawsMany: Phrase<CardScript> = draw(
        "target player draws {n} cards", "target player draws cards",
        count = null, target = Targets.bound(), requirements = listOf(Targets.player()),
    )

    /** "Target **opponent** draws a card." — Bargain, Trade Secrets, Lord of Tresserhorn. */
    private val targetOpponentDrawsOne: Phrase<CardScript> = draw(
        "target opponent draws a card", "target opponent draws a card",
        count = 1, target = Targets.bound(), requirements = listOf(Targets.opponent()),
    )

    private val targetOpponentDrawsMany: Phrase<CardScript> = draw(
        "target opponent draws {n} cards", "target opponent draws cards",
        count = null, target = Targets.bound(), requirements = listOf(Targets.opponent()),
    )

    // ---------------------------------------------------------------------------------------
    // One permanent, one verb
    // ---------------------------------------------------------------------------------------

    /**
     * The same verb over **every quantifier English prints in front of "target"** — "Destroy target
     * creature.", "Destroy up to one target creature.", "Destroy two target lands.", "Destroy up to
     * three target creatures.", "Destroy up to X target artifacts." One declaration, one rule per
     * row of [Targets.quantifiers].
     *
     * This replaced two hand-copied shapes — a singular one and a plural one — and the reason to
     * collapse them is what the copies had drifted into: "tap up to three target creatures" was
     * written because a card needed it and "destroy up to three target creatures" was not, on a
     * grammar that already read both halves of that sentence. A quantifier that is a row cannot be
     * present on one verb and missing from another, which is the whole of what this buys.
     *
     * ### Two templates, because English agrees in number past the noun
     *
     * [singular] and [plural] are usually the same string, and for two verbs they are not: "return
     * target creature to **its owner's hand**" pluralizes to "… to **their owners' hands**". The
     * agreement reaches past the noun phrase, so it cannot live in the [Filters] cascade the way the
     * noun's own plural does, and a shape taking one template would have had to spell those verbs by
     * hand — which is the state being replaced. Both templates carry
     * [Targets.QUANTIFIER_PLACEHOLDER] where the quantifier goes; it is a *substitution* rather than
     * a slot, for the reason [Targets.Quantifier] gives.
     *
     * ### What a row decides
     *
     * A plural row admits more than one target, so its effect is a `ForEachTargetEffect` over
     * `ContextTarget(0)` and its noun comes from [Filters.plural]; a singular row keeps the
     * [Targets.bound] reference and [Filters.filter].
     *
     * The `match` half is an **equality test against what `build` would have produced**, not a
     * structural walk. That is deliberate and it is the discipline the whole file follows: a matcher
     * that inspected only the fields it cared about would happily print a script carrying extra
     * content it never looked at, which round-trips and loses meaning — the reversible-but-wrong
     * class. Reconstructing the whole script and comparing makes the check exhaustive by
     * construction, so a rule cannot fall behind the effect it prints — and here it also does the
     * work of telling the rows apart, since a count, an `optional` flag or a `dynamicMaxCount` its
     * own row does not spell is exactly what makes that comparison fail.
     */
    private fun quantifiedPermanentSteps(
        singular: String,
        name: String,
        plural: String = singular,
        pluralAlternate: String? = null,
        quantifiers: List<Targets.Quantifier> = Targets.quantifiers,
        effect: (EffectTarget) -> Effect,
    ): List<Phrase<CardScript>> = quantifiers.map { quantifier ->
        fun scriptFor(count: Int, filter: GameObjectFilter) = CardScript(
            spellEffect = quantifier.effectOver(effect),
            targetRequirements = listOf(quantifier.requirement(count, filter)),
        )
        phrase(
            quantifier.splice(if (quantifier.plural) plural else singular),
            name = "$name, ${quantifier.name}",
        ) {
            if (quantifier.plural && pluralAlternate != null) {
                alsoSpelled(quantifier.splice(pluralAlternate), "$name, ${quantifier.name} (older possessive)")
            }
            if (quantifier.counted) slot(Targets.COUNT_SLOT, Cardinals.word)
            slot("filter", if (quantifier.plural) Filters.plural else Filters.filter)
            build {
                scriptFor(if (quantifier.counted) it.int(Targets.COUNT_SLOT) else 1, it.value("filter"))
            }
            match { script ->
                val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                val filter = Targets.targetedFilter(requirement) ?: return@match null
                // A row spelling no count reconstructs at one, so a requirement carrying two fails
                // the comparison below rather than printing without its number.
                val count = if (quantifier.counted) requirement.count else 1
                if (quantifier.counted && !Cardinals.spellable(count)) return@match null
                if (script != scriptFor(count, filter)) return@match null
                bind(Targets.COUNT_SLOT to count, "filter" to filter)
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Counted verbs — "scry 2", "you gain 3 life", "target player gains 3 life"
    // ---------------------------------------------------------------------------------------

    /**
     * A verb whose only variable is a number written in **digits**.
     *
     * Digits, not [Cardinals.word]: Oracle spells a *quantity of cards* as a word ("draw two cards")
     * and a *quantity of life, damage or counters* as a numeral ("you gain 3 life", "deals 2
     * damage"). The two are different conventions in the same text, which is why the draw rules
     * above take one leaf and these take the other — and why neither can borrow the other's, in
     * either direction.
     *
     * The shape takes both halves of the inversion explicitly. `script` is the forward direction and
     * `count` reads the number back out of the effect, because there is no general way to invert an
     * arbitrary builder. Everything *else* the script might carry is still checked the fail-closed
     * way the rest of this file is: `count` only recovers the number, and the equality against
     * `script(n)` is what refuses to print a script carrying anything the sentence does not say.
     */
    private fun countedStep(
        template: String,
        name: String,
        script: (Int) -> CardScript,
        count: (Effect) -> Int?,
    ): Phrase<CardScript> = phrase(template, name = name) {
        slot("n", Primitives.cardinal)
        if (template.contains("{self}")) slot("self", Primitives.self)
        build { script(it.int("n")) }
        match { model ->
            val amount = count(model.spellEffect ?: return@match null) ?: return@match null
            if (model != script(amount)) return@match null
            bind("n" to amount, "self" to Unit)
        }
    }

    /**
     * A counted verb and its **"equal to …" sibling**, generated from one call site.
     *
     * Oracle spells one quantity two ways and the model stores one value: "you gain 3 life" puts the
     * number where a numeral goes, and "you gain life equal to the number of Swamps you control"
     * moves it behind the noun as a whole clause. Neither template can be derived from the other —
     * the amount changes *position*, not just spelling — so the pair is two strings; what must not
     * be two is the script, the reader and the fail-closed reconstruction, because those are what a
     * second copy would drift on. This is [mayWrap]'s shape one axis over: one call site,
     * both printed forms.
     *
     * **The forms are disjoint by domain, not by alternation order.** A `Fixed` amount is the
     * numeral and everything else is the clause, so each rule refuses the other's values in `match`
     * and printing stays determined by the model — the same fix `drawOne` versus [Cardinals.word]
     * gets.
     *
     * ### Where the clause goes, and why the model decides
     *
     * A damage sentence puts the "equal to …" clause in **two** places, and both are real Oracle:
     * "deals damage to target creature equal to the number of Mountains you control" (Spitting
     * Earth) trails it, and "deals damage equal to its power to target creature" (every fight-like
     * card) leads with it. 195 printed lines take the first order and 152 the second, so neither is
     * a minority spelling to decline — but two rules that can each print one model is printing left
     * to alternation order, which this module treats as a latent bug rather than a preference.
     *
     * The split the corpus actually draws is on the **shape of the amount**: a property read off an
     * object ("its power", "the number of +1/+1 counters on it") leads, and everything else — the
     * board and zone tallies, which are long noun phrases — trails. That is a fact about the model,
     * so [leading] and the trailing form take disjoint halves of `DynamicAmount` and each refuses
     * the other's. English is following the heavy-noun-phrase rule; `EntityProperty` is where the
     * light ones live.
     *
     * That the amount is a slot at all is what makes this multiplicative: every counted verb naming
     * a second spelling reads the whole of [Amounts.count], and every row added to that vocabulary
     * reaches every one of these verbs without being told.
     */
    private fun countedStepPair(
        template: String,
        equalTo: String,
        name: String,
        script: (DynamicAmount) -> CardScript,
        amount: (Effect) -> DynamicAmount?,
        leading: String? = null,
        clauseDomain: (DynamicAmount) -> Boolean = { true },
        spelledElsewhere: ((DynamicAmount) -> Boolean)? = null,
    ): List<Phrase<CardScript>> {
        /** The amount this model carries, or null when it is not in [domain]. */
        fun amountIn(model: CardScript, domain: (DynamicAmount) -> Boolean): DynamicAmount? {
            val value = amount(model.spellEffect ?: return null) ?: return null
            if (model != script(value)) return null
            return value.takeIf(domain)
        }

        fun clause(surface: String, ruleName: String, domain: (DynamicAmount) -> Boolean) =
            phrase<CardScript>(surface, name = ruleName) {
                slot("amount", Amounts.count)
                if (surface.contains("{self}")) slot("self", Primitives.self)
                build { bindings -> bindings.value<DynamicAmount>("amount").takeIf(domain)?.let(script) }
                match { model -> amountIn(model, domain)?.let { bind("amount" to it, "self" to Unit) } }
            }

        val numeral = phrase<CardScript>(template, name = name) {
            slot("n", Primitives.cardinal)
            if (template.contains("{self}")) slot("self", Primitives.self)
            build { script(DynamicAmount.Fixed(it.int("n"))) }
            match { model ->
                val fixed = amountIn(model) { it is DynamicAmount.Fixed } as? DynamicAmount.Fixed
                    ?: return@match null
                bind("n" to fixed.amount, "self" to Unit)
            }
        }
        if (leading == null) {
            return listOfNotNull(
                numeral,
                clause(equalTo, "$name, by a count") { it !is DynamicAmount.Fixed && clauseDomain(it) },
                // The values another family owns the printed form of, read here and printed there.
                // Two rules over one surface with disjoint domains, which is what lets a verb whose
                // amount has a second spelling stay unambiguous in both directions — see
                // [countedSteps]' life rows, the only caller, for the collision this resolves.
                spelledElsewhere?.let { elsewhere ->
                    alternate(
                        clause(equalTo, "$name, by a count spelled as a distributive") {
                            it !is DynamicAmount.Fixed && elsewhere(it)
                        }
                    )
                },
            )
        }
        val heavy = { value: DynamicAmount -> value !is DynamicAmount.Fixed && value !is DynamicAmount.EntityProperty }
        val light = { value: DynamicAmount -> value is DynamicAmount.EntityProperty }
        return listOf(
            numeral,
            clause(equalTo, "$name, by a count", heavy),
            clause(leading, "$name, by a property of an object", light),
            alternate(clause(equalTo, "$name, by a property of an object (trailing)", light)),
            alternate(clause(leading, "$name, by a count (leading)", heavy)),
        )
    }

    /**
     * The same shape over a [DynamicAmount] the text names in words rather than in digits — "deals
     * **X** damage", "gains life equal to the number of Mountains you control".
     *
     * Kept apart from [countedStep] rather than generalized over the amount, because the *printed
     * form* of the amount is not a slot at all in these: "X" is a literal, and "equal to the number
     * of …" is a whole clause. What varies is which amount the template denotes, so the amount is a
     * parameter of the rule and not of the sentence.
     */
    private fun amountStep(
        template: String,
        name: String,
        amount: DynamicAmount,
        script: (DynamicAmount) -> CardScript,
    ): Phrase<CardScript> = phrase(template, name = name) {
        if (template.contains("{self}")) slot("self", Primitives.self)
        build { script(amount) }
        match { if (it == script(amount)) bind("self" to Unit) else null }
    }

    /**
     * The **"may" contraction**, as a pair of lowerings a [LifeChange] row can carry.
     *
     * [mayClause] cannot reach these. It spells "you may {inner}" over a clause that states no
     * subject of its own ("draw a card"), and a clause that states "you" would come back as "you may
     * you gain 3 life": English contracts the wrapper's subject with the clause's, and the model is
     * the same `Effects.May` either way. So the contraction is a printed-shape fact, and it is written
     * as a *variant of the same row* rather than as a rule of its own — one call site, and the
     * numeral and the "equal to …" clause both inherit the wrapper, which is what stops the two
     * drifting.
     */
    private fun mayWrap(script: (DynamicAmount) -> CardScript): (DynamicAmount) -> CardScript =
        { amount -> wrap(script(amount)) { Effects.May(it) } ?: script(amount) }

    /** [mayWrap]'s inverse: the amount under the decision, or null when the gate is not one. */
    private fun mayUnwrap(amount: (Effect) -> DynamicAmount?): (Effect) -> DynamicAmount? = { effect ->
        val gated = effect as? GatedEffect
        if (gated == null || gated.gate !is Gate.MayDecide || gated != Effects.May(gated.then)) {
            null
        } else {
            amount(gated.then)
        }
    }

    // ---------------------------------------------------------------------------------------
    // The life verbs — one table over the recipient, in both of Oracle's spellings
    // ---------------------------------------------------------------------------------------

    /**
     * One life-changing sentence: who it names, what it builds, and which of its amounts belong to
     * it rather than to a family that spells them another way.
     *
     * A table because the seven rows differ in exactly two printed words and one `EffectTarget`.
     * The two templates are both spelled out for [countedStepPair]'s reason — the amount changes
     * *position* between them, not just spelling, so neither string derives from the other — while
     * the script, the reader and the fail-closed reconstruction are written once per row.
     */
    private data class LifeChange(
        /** "you gain {n} life" — the numeral spelling. */
        val numeral: String,
        /** "you gain life equal to {amount}" — the clause spelling of the same value. */
        val equalTo: String,
        val name: String,
        val script: (DynamicAmount) -> CardScript,
        val amount: (Effect) -> DynamicAmount?,
        /** Which amounts this row's clause may print; see [gainLifeSpelledAsForEach]. */
        val clauseDomain: (DynamicAmount) -> Boolean = { true },
        /** …and which are another family's to print, read here as an `alternate`. */
        val spelledElsewhere: ((DynamicAmount) -> Boolean)? = null,
    )

    /**
     * **A battlefield tally, in any of the shapes [gainLifeForEachScope] and [gainLifePerAttacker]
     * build** — the domain "you gain" hands to the distributive spelling.
     *
     * This predicate is the whole of the collision the life rows used to decline over. "You gain 1
     * life for each creature you control" and "You gain life equal to the number of creatures you
     * control" are one model, Oracle prints the first 131 times against the second's 23, and two
     * rules that can each print it is the ambiguity this module never resolves by ordering.
     *
     * The resolution is the module's first-listed one — **disjoint domains** — applied to the
     * *amount* rather than to the sentence: the distributive keeps the tallies it can print, the
     * "equal to" clause keeps everything else — this predicate's complement — and the lines that
     * print the clause over one of those tallies read through an `alternate` and print back as the
     * distributive. That is strictly better than the two alternatives the older KDoc
     * here weighed. Refusing the clause outright loses those lines; making the *whole* clause an
     * alternate loses the graveyard and hand counts, which no distributive rule can print. Splitting
     * the domain loses neither, because each half has exactly one printer.
     *
     * The predicate is what the distributive can **print**, not what it can read, and the two are
     * not the same set. [Amounts.scopes]' bare row is an `alternate` — English omits the clause and
     * means the whole battlefield — so a tally only that row could spell has no canonical printer
     * over there and stays this band's. Testing `canonical` is what makes the partition total:
     * every value has exactly one printer, in one of the two families, and none has two.
     *
     * Written as a function rather than read off the two families' own rules because those are
     * declared several hundred lines below this one and an initializer that reached them would read
     * a null — but it is still one definition with two readers, which is what stops the halves
     * drifting.
     *
     * `Player.TargetOpponent` is absent for a reason worth stating: the distributive's targeted row
     * puts a `TargetRequirement` beside the aggregate, so its script differs from this band's in a
     * second place. [Amounts.count] cannot build that value at all — its three scopes are the
     * untargeted ones — so the case is unreachable rather than handled.
     */
    private fun gainLifeSpelledAsForEach(value: DynamicAmount): Boolean {
        val multiplied = value as? DynamicAmount.Multiply
        if (multiplied != null && multiplied.multiplier < 2) return false
        val aggregate = (multiplied?.amount ?: value) as? DynamicAmount.AggregateBattlefield ?: return false
        // Anything the families do not build with the defaults — an `excludeSelf` tally, an
        // aggregation that is not a count — is not theirs to print, so it stays here.
        if (aggregate != DynamicAmount.AggregateBattlefield(aggregate.player, aggregate.filter)) return false
        // [gainLifePerAttacker]: one fixed noun, and only in its multiplying spelling.
        if (aggregate.player == Player.EachOpponent) {
            return multiplied != null && aggregate.filter == GameObjectFilter.Creature.attacking()
        }
        return Amounts.scopes.any {
            it.canonical && it.player == aggregate.player && it.narrowing(aggregate.filter) != null
        }
    }

    /**
     * The seven printed sentences that change a life total by an amount.
     *
     * The recipient is a row rather than a slot for [castPrefixes]' reason: it is a `Player` on the
     * effect (or a `TargetRequirement` beside it), and a slot there would let one rule print four
     * separate printed sentences.
     */
    private val lifeChanges: List<LifeChange> = listOf(
        LifeChange(
            "you gain {n} life", "you gain life equal to {amount}", "you gain life",
            script = { CardScript(spellEffect = Effects.GainLife(it)) },
            amount = ::lifeGainedAmount,
            clauseDomain = { !gainLifeSpelledAsForEach(it) },
            spelledElsewhere = ::gainLifeSpelledAsForEach,
        ),
        LifeChange(
            "you may gain {n} life", "you may gain life equal to {amount}", "you may gain life",
            script = mayWrap { CardScript(spellEffect = Effects.GainLife(it)) },
            amount = mayUnwrap(::lifeGainedAmount),
            // No distributive twin: [gainLifeForEach] builds a bare `GainLife`, never a gated one,
            // so nothing else can print these and the clause keeps the whole vocabulary.
        ),
        LifeChange(
            "target player gains {n} life", "target player gains life equal to {amount}",
            "target player gains life",
            script = {
                CardScript(
                    spellEffect = Effects.GainLife(it, Targets.bound()),
                    targetRequirements = listOf(Targets.player()),
                )
            },
            amount = ::lifeGainedAmount,
        ),
        LifeChange(
            "you lose {n} life", "you lose life equal to {amount}", "you lose life",
            script = { CardScript(spellEffect = Effects.LoseLife(it, EffectTarget.Controller)) },
            amount = ::lifeLostAmount,
        ),
        LifeChange(
            // "Each opponent loses 2 life" — the drain half of Bloomburrow's Bats, and 600-odd cards
            // corpus-wide. `Effects.DrainLife` is not in the way — that is Exsanguinate's
            // "…you gain life equal to the life lost this way", a different sentence and a different
            // type; a fixed-both-ways drain is the `Composite` the sequence rules already build.
            "each opponent loses {n} life", "each opponent loses life equal to {amount}",
            "each opponent loses life",
            script = {
                CardScript(spellEffect = Effects.LoseLife(it, EffectTarget.PlayerRef(Player.EachOpponent)))
            },
            amount = ::lifeLostAmount,
        ),
        LifeChange(
            // "Whenever an opponent draws a card, that player loses 1 life." — Scrawling Crawler.
            // "That player" is the one the trigger named, `Player.TriggeringPlayer`, exactly as in
            // [damageRecipients]' row; a run that also declares a target refuses it (see the
            // `namesPlayer` guard in `merge`), because there it would name the target's owner.
            "that player loses {n} life", "that player loses life equal to {amount}",
            "that player loses life",
            script = {
                CardScript(spellEffect = Effects.LoseLife(it, EffectTarget.PlayerRef(Player.TriggeringPlayer)))
            },
            amount = ::lifeLostAmount,
        ),
        LifeChange(
            "target player loses {n} life", "target player loses life equal to {amount}",
            "target player loses life",
            script = {
                CardScript(
                    spellEffect = Effects.LoseLife(it, Targets.bound()),
                    targetRequirements = listOf(Targets.player()),
                )
            },
            amount = ::lifeLostAmount,
        ),
        LifeChange(
            // "Target opponent loses 2 life and you gain 2 life." — the targeted drain (Highway
            // Robber, Vengeful Bloodwitch, Collective Brutality's third mode). Its own row rather than
            // a widening of "target player" for [draw]'s reason: `TargetOpponent` is a requirement of
            // its own, not a narrowing of `TargetPlayer`, so the subject picks the requirement.
            "target opponent loses {n} life", "target opponent loses life equal to {amount}",
            "target opponent loses life",
            script = {
                CardScript(
                    spellEffect = Effects.LoseLife(it, Targets.bound()),
                    targetRequirements = listOf(Targets.opponent()),
                )
            },
            amount = ::lifeLostAmount,
        ),
        LifeChange(
            // "Whenever ~ attacks, defending player loses 1 life and you gain 1 life." — Odious
            // Witch and the attack-drain family, plus afflict's reminder text and the
            // becomes-blocked payoffs.
            //
            // The recipient only *means* anything inside a combat trigger, and no rule here can see
            // the sentence it lands in — but that is not the ambiguity the module refuses to
            // register, because the surface denotes exactly one model wherever it appears. Oracle
            // prints the phrase in no other position, so a card that made it meaningless would have
            // to be written first.
            "defending player loses {n} life", "defending player loses life equal to {amount}",
            "defending player loses life",
            script = {
                CardScript(spellEffect = Effects.LoseLife(it, EffectTarget.PlayerRef(Player.DefendingPlayer)))
            },
            amount = ::lifeLostAmount,
        ),
    )

    /**
     * **Whom a damage sentence can name**, when the recipient is a fixed phrase rather than a filtered
     * noun — "any target", "target player", "each opponent".
     *
     * A table because two sentence families read it: the counted verb ([countedSteps], "~ deals 3
     * damage to any target") and the characteristic one ([damageByProperty], "~ deals damage equal
     * to its power to any target"). They differ in the amount and in who deals the damage, never in
     * the recipient, so the recipient is written once and each row carries its whole script.
     *
     * Each row is its own sentence rather than a player slot because the `EffectTarget` shapes differ
     * — "each opponent" and "that player" name a player the model already knows, so they declare no
     * requirement, while the targeted rows do — and a slot spanning both would let a rule print a
     * targeted clause without its requirement. "That player" is the one whose step triggered
     * (Lavaborn Muse); "target opponent or planeswalker" is the modern redirection wording and a
     * requirement type of its own rather than a filter.
     */
    private class DamageRecipient(
        val words: String,
        val name: String,
        val recipient: EffectTarget,
        val requirement: TargetRequirement?,
    ) {
        /** The whole script: [amount] dealt to this recipient, by [damageSource] when it isn't the source. */
        fun script(amount: DynamicAmount, damageSource: EffectTarget? = null) = CardScript(
            spellEffect = Effects.DealDamage(amount, recipient, damageSource),
            targetRequirements = listOfNotNull(requirement),
        )
    }

    private val damageRecipients: List<DamageRecipient> = listOf(
        DamageRecipient("any target", "deals damage to any target", Targets.bound(), Targets.any()),
        DamageRecipient(
            "that player", "deals damage to the triggering player",
            EffectTarget.PlayerRef(Player.TriggeringPlayer), null,
        ),
        DamageRecipient("target player", "deals damage to target player", Targets.bound(), Targets.player()),
        DamageRecipient("target opponent", "deals damage to target opponent", Targets.bound(), Targets.opponent()),
        DamageRecipient(
            "each opponent", "deals damage to each opponent",
            EffectTarget.PlayerRef(Player.EachOpponent), null,
        ),
        DamageRecipient("you", "deals damage to you", EffectTarget.PlayerRef(Player.You), null),
        DamageRecipient(
            "target opponent or planeswalker", "deals damage to target opponent or planeswalker",
            Targets.bound(), Targets.opponentOrPlaneswalker(),
        ),
        DamageRecipient(
            "target player or planeswalker", "deals damage to target player or planeswalker",
            Targets.bound(), Targets.playerOrPlaneswalker(),
        ),
    )

    /**
     * The counted verbs. Those whose amount Oracle also spells as an "equal to …" clause are
     * [countedStepPair]s, so both printed forms come from one call site and one reconstruction;
     * scry and surveil are not, because their SDK count is an `Int` and no card writes them any way
     * but as a numeral.
     *
     * The life rows are the table above, in both spellings. They read [Amounts.count] whole, which
     * is what makes the pair multiplicative: every row that vocabulary gains — the graveyard and
     * hand tallies, the superlatives, the turn tallies — reaches all seven sentences without being
     * told. The amount that is a *characteristic of an object* is not in that vocabulary and cannot
     * be, because the word naming the object means a different object in each sentence position;
     * see [lifeByProperty], which is the same seven rows over an amount instantiated per position.
     */
    private val countedSteps: List<Phrase<CardScript>> = listOf(
        lifeChanges.flatMap { row ->
            countedStepPair(
                row.numeral, row.equalTo, row.name,
                script = row.script,
                amount = row.amount,
                clauseDomain = row.clauseDomain,
                spelledElsewhere = row.spelledElsewhere,
            )
        },
        listOf(
            countedStep(
                "scry {n}", "scry",
                script = { CardScript(spellEffect = Effects.Scry(it)) },
                count = { (it as? ScryEffect)?.count },
            ),
            countedStep(
                "surveil {n}", "surveil",
                script = { CardScript(spellEffect = Effects.Surveil(it)) },
                count = { (it as? SurveilEffect)?.count },
            ),
        ),
        damageRecipients.flatMap { row ->
            countedStepPair(
                "{self} deals {n} damage to ${row.words}",
                "{self} deals damage to ${row.words} equal to {amount}",
                row.name,
                script = { row.script(it) },
                amount = ::damageDealtAmount,
                leading = "{self} deals damage equal to {amount} to ${row.words}",
            )
        },
    ).flatten()

    /**
     * The clauses whose whole sentence is one published effect and whose only variable, if any, is a
     * noun phrase the ordinary vocabularies already spell.
     *
     * Each unlocks a single card, which the module's rule says needs a stated reason, and the reason
     * is the same for every one: the *model* is a single effect type or a single published
     * `Patterns` recipe, so the sentence is the unit and there is no smaller rule to write. A shape
     * parameterized over them would be a factory with one member each.
     */
    private val sentenceClauses: List<Phrase<CardScript>> = listOf(
        // Unstable Hulk's drawback, and the only turn-skipping sentence in the set.
        constantClause("you skip your next turn", "you skip your next turn", Effects.SkipNextTurn()),
        // "The Ring tempts you" (CR 701.54) — a keyword action with no variable; the tempted player
        // is the controller, the effect's default.
        constantClause("the Ring tempts you", "the Ring tempts you", Effects.TheRingTemptsYou()),
        // "Proliferate" (CR 701.34) — the untargeted keyword action; the permanents and players are
        // chosen on resolution, so the effect carries no target. The targeted single-object form
        // (Powerful Broker) is printed as its own sentence and is not this row.
        constantClause("proliferate", "proliferate", Effects.Proliferate()),
        // Willbender. `Targets.SpellOrAbilityWithSingleTarget` is a whole requirement rather than a
        // filter — a spell *or* an ability is not an object the noun-phrase cascade can name — so
        // the requirement is slotted verbatim and the effect reads nothing from it.
        run {
            val script = CardScript(
                spellEffect = Effects.ChangeTarget(),
                targetRequirements = listOf(TargetObject(filter = TargetFilter.SpellOrAbilityOnStack)),
            )
            phrase<CardScript>(
                "change the target of target spell or ability with a single target",
                name = "change a spell's target",
            ) {
                build { script }
                match { if (it == script) bind() else null }
            }
        },
        // Planar Guide. Two printed sentences and one recipe: the exile *links* the cards it removed
        // and the delayed trigger returns that link, so the second sentence's "those cards" is the
        // first sentence's slot and neither half denotes anything alone.
        run {
            val script = CardScript(
                spellEffect = Effects.ExileGroupAndLink(GroupFilter.AllCreatures) then CreateDelayedTriggerEffect(
                    step = Step.END,
                    effect = Effects.ReturnLinkedExileUnderOwnersControl(),
                )
            )
            phrase<CardScript>(
                "exile all creatures. at the beginning of the next end step, return those cards to " +
                    "the battlefield under their owners' control",
                name = "exile all creatures and return them",
            ) {
                build { script }
                match { if (it == script) bind() else null }
            }
        },
        // Goblin Assassin. "A creature of their choice" is what an edict aimed at every player means,
        // and `ForEachPlayerEffect` rebinding the controller per player is what makes "their" work —
        // which is why the inner sacrifice names `Controller` rather than a player reference.
        run {
            val script = CardScript(
                spellEffect = ForEachPlayerEffect(
                    players = Player.Each,
                    effects = listOf(
                        FlipCoinEffect(
                            lostEffect = ForceSacrificeEffect(
                                filter = GameObjectFilter.Creature,
                                count = 1,
                                target = EffectTarget.Controller,
                            ),
                            hasWinner = false,
                        )
                    ),
                )
            )
            phrase<CardScript>(
                "each player flips a coin. each player whose coin comes up tails sacrifices a " +
                    "creature of their choice",
                name = "each player flips a coin and may sacrifice",
            ) {
                build { script }
                match { if (it == script) bind() else null }
            }
        },
        // Beacon of Destiny. One effect with two references and no variable: the damage you would
        // take is redirected to the source.
        run {
            val script = CardScript(
                spellEffect = RedirectDamageFromChosenSourceEffect(
                    protectedTarget = EffectTarget.Controller,
                    redirectTo = EffectTarget.Self,
                )
            )
            phrase<CardScript>(
                "the next time a source of your choice would deal damage to you this turn, that " +
                    "damage is dealt to {self} instead",
                name = "redirect the next damage to the source",
            ) {
                slot("self", Primitives.self)
                build { script }
                match { if (it == script) bind("self" to Unit) else null }
            }
        },
        // Riptide Mangler. The target is *read* rather than acted on — the effect sets the source's
        // base power to the chosen creature's — so the requirement is declared and the reference in
        // the effect is a `targetPower`, not a bound variable.
        run {
            fun scriptFor(filter: GameObjectFilter) = CardScript(
                spellEffect = Effects.SetBasePower(
                    target = EffectTarget.Self,
                    power = DynamicAmounts.targetPower(0),
                ),
                targetRequirements = listOf(Targets.permanent(filter)),
            )
            phrase<CardScript>(
                "change {self}'s base power to target {filter}'s power",
                name = "set the source's base power to a target's",
            ) {
                slot("self", Primitives.self)
                slot("filter", Filters.filter)
                build { scriptFor(it.value("filter")) }
                match { script ->
                    val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                    val filter = Targets.permanentFilter(requirement) ?: return@match null
                    if (script != scriptFor(filter)) return@match null
                    bind("self" to Unit, "filter" to filter)
                }
            }
        },
    )

    /** A whole sentence that denotes one fixed effect and nothing else. */
    private fun constantClause(template: String, name: String, effect: Effect): Phrase<CardScript> {
        val script = CardScript(spellEffect = effect)
        return phrase(template, name = name) {
            build { script }
            match { if (it == script) bind() else null }
        }
    }

    /**
     * "You may exchange control of target creature you control and target creature an opponent
     * controls." — Chromeshell Crab, and the first rule in the grammar that declares **two** targets.
     *
     * The two requirements are named by [Targets.slot], which is what [merge]'s KDoc says the
     * missing piece was: a single fixed slot name is enough only while every rule takes at most one
     * target, and a rule that took two would otherwise produce a script with two requirements both
     * called `target`. Numbering them is the whole fix, and the differential compares slots by
     * position so nothing downstream sees the names.
     */
    private val exchangeControl: Phrase<CardScript> = run {
        fun scriptFor(mine: GameObjectFilter, theirs: GameObjectFilter) = CardScript(
            spellEffect = Effects.May(Effects.ExchangeControl(Targets.bound(0), Targets.bound(1))),
            targetRequirements = listOf(Targets.permanent(mine, 0), Targets.permanent(theirs, 1)),
        )
        phrase("you may exchange control of target {mine} and target {theirs}", name = "exchange control") {
            slot("mine", Filters.filter)
            slot("theirs", Filters.filter)
            build { scriptFor(it.value("mine"), it.value("theirs")) }
            match { script ->
                if (script.targetRequirements.size != 2) return@match null
                val mine = Targets.permanentFilter(script.targetRequirements[0]) ?: return@match null
                val theirs = (script.targetRequirements[1] as? TargetObject)?.filter?.baseFilter
                    ?: return@match null
                if (script != scriptFor(mine, theirs)) return@match null
                bind("mine" to mine, "theirs" to theirs)
            }
        }
    }

    /**
     * "Target creature you control fights target creature you don't control." — the fight
     * (CR 701.14) between two targets one sentence declares, and the second rule after
     * [exchangeControl] to declare two: Savage Punch, Plow Through's and Bushwhack's modes, Contested
     * Cliffs, Domri's −2.
     *
     * The first fighter is a bare target; the second takes the singular quantifier rows, because
     * "fights **up to one** target creature you don't control" is printed and the SDK spells it as
     * the same `optional` flag [Targets.quantifiers] flips. The source, the attached creature and an
     * earlier clause's target fighting a target are [SelfSteps]' — one subject slot per position —
     * and this is the sentence where the subject is itself declared.
     */
    private val fightTargets: List<Phrase<CardScript>> = Targets.singularQuantifiers.filterNot {
        // "Target creature fights **another** target creature" (Pit Fight) contrasts the second
        // target with the first — the SDK's `TargetOther` — where the "other" rows mean
        // `excludeSelf`, which on a spell names nothing. [renumbered] refuses the same reading
        // across two clauses; this sentence declares both in one, so it has to refuse it here.
        it.requirement(1, GameObjectFilter.Creature).let { r -> (r as? TargetObject)?.filter?.excludeSelf == true }
    }.map { quantifier ->
        fun scriptFor(mine: GameObjectFilter, theirs: GameObjectFilter): CardScript? {
            val second = Slots.rename(
                CardScript(targetRequirements = listOf(quantifier.requirement(1, theirs))),
                Targets.SLOT,
                Targets.slot(1),
            ) ?: return null
            return CardScript(
                spellEffect = Effects.Fight(Targets.bound(0), Targets.bound(1)),
                targetRequirements = listOf(Targets.permanent(mine)) + second.targetRequirements,
            )
        }
        phrase(
            quantifier.splice("target {mine} fights {q}target {theirs}"),
            name = "target fights a target, ${quantifier.name}",
        ) {
            slot("mine", Filters.filter)
            slot("theirs", Filters.filter)
            build { scriptFor(it.value("mine"), it.value("theirs")) }
            match { script ->
                if (script.targetRequirements.size != 2) return@match null
                val mine = Targets.permanentFilter(script.targetRequirements[0]) ?: return@match null
                val theirs = Targets.targetedFilter(script.targetRequirements[1]) ?: return@match null
                if (script != scriptFor(mine, theirs)) return@match null
                bind("mine" to mine, "theirs" to theirs)
            }
        }
    }

    /**
     * The one-off clauses: a whole printed sentence that denotes one published effect, with at most
     * one number in it.
     *
     * Each unlocks a single card today, which the module's own rule says needs a stated reason. The
     * reason is the same for all four: the *model* is one effect type with one field, so there is no
     * smaller rule to write — the sentence is the unit, and a shape parameterized over four
     * unrelated effect types would be a factory with one member each.
     */
    private val turnSteps: List<Phrase<CardScript>> = listOf(
        // "You may play up to three additional lands this turn." — Summer Bloom. The count is a
        // word rather than a numeral, so it takes Cardinals rather than [countedStep]'s digit leaf.
        run {
            fun scriptFor(count: Int) = CardScript(spellEffect = PlayAdditionalLandsEffect(count))
            phrase("you may play up to {n} additional lands this turn", name = "play additional lands") {
                slot("n", Cardinals.word)
                build { scriptFor(it.int("n")) }
                match { script ->
                    val count = ((script.spellEffect as? PlayAdditionalLandsEffect)?.count
                        as? DynamicAmount.Fixed)?.amount ?: return@match null
                    if (!Cardinals.spellable(count) || script != scriptFor(count)) return@match null
                    bind("n" to count)
                }
            }
        },
        // "Take an extra turn after this one. At the beginning of that turn's end step, you lose the
        // game." — Last Chance. Two printed sentences and one model: `loseAtEndStep` is a field on
        // the extra turn rather than a second effect, so there is nothing for [sequenceClause] to
        // split and the rule spans both sentences.
        run {
            val script = CardScript(spellEffect = TakeExtraTurnEffect(loseAtEndStep = true))
            phrase(
                "take an extra turn after this one. at the beginning of that turn's end step, you lose the game",
                name = "take an extra turn and lose",
            ) {
                build { script }
                match { if (it == script) bind() else null }
            }
        },
        // "You lose half your life, rounded up." — Cruel Bargain's second sentence.
        run {
            val script = CardScript(
                spellEffect = Effects.LoseLife(
                    DynamicAmount.Divide(DynamicAmount.LifeTotal(Player.You), DynamicAmount.Fixed(2), roundUp = true),
                    EffectTarget.Controller,
                )
            )
            phrase("you lose half your life, rounded up", name = "lose half your life") {
                build { script }
                match { if (it == script) bind() else null }
            }
        },
        // "If target opponent has more cards in hand than you, draw cards equal to the difference." —
        // Balance of Power. The "if" is inside the amount (`nonNegative` around a subtraction) rather
        // than around the effect, so this is one clause and not [conditionalClause]'s shape.
        run {
            val script = CardScript(
                spellEffect = Effects.DrawCards(DynamicAmounts.handSizeDifferenceFromTargetOpponent()),
                targetRequirements = listOf(Targets.opponent()),
            )
            phrase(
                "if target opponent has more cards in hand than you, draw cards equal to the difference",
                name = "draw the hand-size difference",
            ) {
                build { script }
                match { if (it == script) bind() else null }
            }
        },
    )

    // ---------------------------------------------------------------------------------------
    // A count and a filtered target together
    // ---------------------------------------------------------------------------------------

    /**
     * "~ deals 2 damage to target creature." — the same verb as above over a noun phrase rather than
     * over the fixed "any target" / "target player" forms, so it carries two slots instead of one.
     *
     * And, like those, in two printed forms: the numeral and the "equal to …" clause. It is written
     * out here rather than through [countedStepPair] because the target is a *slot* — the pair's
     * script takes the amount alone, and this sentence's script takes the amount and the filter — so
     * sharing the shape would mean parameterizing it over an arity nothing else needs. What is
     * shared is what matters: one `scriptFor`, one reconstruction, and the same domain split
     * (`Fixed` is the numeral, the literal X is `XValue` — [xDamageSteps]' noun-phrase sibling —
     * and everything else is the clause).
     */
    private val damageToTargetPermanent: List<Phrase<CardScript>> = run {
        fun scriptFor(
            quantifier: Targets.Quantifier,
            amount: DynamicAmount,
            filter: GameObjectFilter,
        ) = CardScript(
            spellEffect = Effects.DealDamage(amount, Targets.bound()),
            targetRequirements = listOf(quantifier.requirement(1, filter)),
        )

        fun readBack(
            quantifier: Targets.Quantifier,
            script: CardScript,
            domain: (DynamicAmount) -> Boolean,
        ): Pair<DynamicAmount, GameObjectFilter>? {
            val amount = damageDealtAmount(script.spellEffect ?: return null) ?: return null
            if (!domain(amount)) return null
            val requirement = script.targetRequirements.singleOrNull() ?: return null
            val filter = Targets.targetedFilter(requirement) ?: return null
            if (script != scriptFor(quantifier, amount, filter)) return null
            return amount to filter
        }

        val bare = Targets.singularQuantifiers.first { !it.counted && it.prefix.isEmpty() }

        val heavy = { value: DynamicAmount -> value !is DynamicAmount.Fixed && value !is DynamicAmount.EntityProperty }
        val light = { value: DynamicAmount -> value is DynamicAmount.EntityProperty }

        fun clause(surface: String, ruleName: String, domain: (DynamicAmount) -> Boolean) =
            phrase<CardScript>(surface, name = ruleName) {
                slot("self", Primitives.self)
                slot("amount", Amounts.count)
                slot("filter", Filters.filter)
                build { bindings ->
                    bindings.value<DynamicAmount>("amount").takeIf(domain)
                        ?.let { scriptFor(bare, it, bindings.value("filter")) }
                }
                match { script ->
                    val (amount, filter) = readBack(bare, script, domain) ?: return@match null
                    bind("self" to Unit, "amount" to amount, "filter" to filter)
                }
            }

        // The numeral form takes the two singular quantifier rows — 11 printed lines, all of them
        // "up to one" (Chainsaw, Stress Dream, Mjölnir, Path to the World Tree). The plural rows are
        // deliberately absent for the reason [Targets.singularQuantifiers] states: damage over several
        // targets is spelled "divided as you choose among …" and is a different requirement.
        //
        // The "equal to …" clause forms keep the bare row alone, because the corpus prints no
        // quantified line for either of them — factor when the first member appears, not before.
        Targets.singularQuantifiers.map { quantifier ->
            phrase<CardScript>(
                quantifier.splice("{self} deals {n} damage to {q}target {filter}"),
                name = "deals damage to target permanent, ${quantifier.name}",
            ) {
                slot("self", Primitives.self)
                slot("n", Primitives.cardinal)
                slot("filter", Filters.filter)
                build { scriptFor(quantifier, DynamicAmount.Fixed(it.int("n")), it.value("filter")) }
                match { script ->
                    val (amount, filter) =
                        readBack(quantifier, script) { it is DynamicAmount.Fixed } ?: return@match null
                    bind("self" to Unit, "n" to (amount as DynamicAmount.Fixed).amount, "filter" to filter)
                }
            }
        } + listOf(
            phrase<CardScript>(
                "{self} deals X damage to target {filter}",
                name = "deals X damage to target permanent",
            ) {
                slot("self", Primitives.self)
                slot("filter", Filters.filter)

                build {
                    scriptFor(bare, DynamicAmount.XValue, it.value("filter"))
                }

                match { script ->
                    val (_, filter) = readBack(bare, script) {
                        it == DynamicAmount.XValue
                    } ?: return@match null

                    bind("self" to Unit, "filter" to filter)
                }
            },
            clause(
                "{self} deals damage to target {filter} equal to {amount}",
                "deals damage to target permanent, by a count",
                heavy,
            ),
            clause(
                "{self} deals damage equal to {amount} to target {filter}",
                "deals damage to target permanent, by a property of an object",
                light,
            ),
            // The minority order for each domain: real Oracle, never printed. See
            // [countedStepPair] for the split and the counts behind it.
            alternate(
                clause(
                    "{self} deals damage to target {filter} equal to {amount}",
                    "deals damage to target permanent, by a property of an object (trailing)",
                    light,
                )
            ),
            alternate(
                clause(
                    "{self} deals damage equal to {amount} to target {filter}",
                    "deals damage to target permanent, by a count (leading)",
                    heavy,
                )
            ),
        )
    }

    /**
     * "Target creature gets +3/+3 until end of turn." — the pump spell, over each row of
     * [Targets.quantifiers] ("Up to two target creatures each get +2/+2 until end of turn.").
     *
     * The duration is spelled by the template and *not* by a slot: `Duration.EndOfTurn` is
     * `ModifyStats`'s default, and every other duration the SDK has ("as long as", "until your next
     * turn", `WhileSourceTapped`) is a different sentence rather than a different word in this one.
     * The reconstruct-and-compare in `match` is what makes that safe — a script whose duration is
     * anything else refuses to print here rather than losing the distinction.
     *
     * The **second** family to slot the quantifier table, and the reason it is a table: this
     * sentence shares nothing with [quantifiedPermanentSteps] but the noun phrase — it carries a
     * fronted spelling, a stat modifier and a verb that agrees in number — so a quantifier written
     * into one shape would have had to be written into the other. What the two share instead is the
     * table and the [effectOver]/[memberOf] pair.
     */
    private val pumpTargetPermanent: List<Phrase<CardScript>> = statChanges.flatMap { change ->
        Targets.quantifiers.map { quantifier -> pumpTargetPermanent(change, quantifier) }
    }

    private fun pumpTargetPermanent(change: StatChange, quantifier: Targets.Quantifier): Phrase<CardScript> {
        fun scriptFor(count: Int, modifiers: Pair<Int, Int>, filter: GameObjectFilter) = CardScript(
            spellEffect = quantifier.effectOver { change.effect(modifiers, it) },
            targetRequirements = listOf(quantifier.requirement(count, filter)),
        )
        // "gets" for one creature and "each get" for several: the verb agrees with the quantifier,
        // which is the same reason [quantifiedPermanentSteps] takes two templates.
        val template = quantifier.splice(
            if (quantifier.plural) {
                "{q}target {filter} ${change.plural} until end of turn"
            } else {
                "{q}target {filter} ${change.singular} until end of turn"
            }
        )
        return phrase(template, name = "pump, ${quantifier.name}${change.tag}") {
            frontedDuration()
            if (quantifier.counted) slot(Targets.COUNT_SLOT, Cardinals.word)
            slot("filter", if (quantifier.plural) Filters.plural else Filters.filter)
            slot("mod", change.leaf)
            build {
                scriptFor(
                    if (quantifier.counted) it.int(Targets.COUNT_SLOT) else 1,
                    it.value("mod"),
                    it.value("filter"),
                )
            }
            match { script ->
                val modifiers = change.read(quantifier.memberOf(script.spellEffect)) ?: return@match null
                val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                val filter = Targets.targetedFilter(requirement) ?: return@match null
                val count = if (quantifier.counted) requirement.count else 1
                if (quantifier.counted && !Cardinals.spellable(count)) return@match null
                if (script != scriptFor(count, modifiers, filter)) return@match null
                bind(Targets.COUNT_SLOT to count, "filter" to filter, "mod" to modifiers)
            }
        }
    }

    /**
     * "You may have target creature get -1/-1 until end of turn." — Dreamspoiler Witches, Dream
     * Spoilers' Lorwyn original, Wren's Run Hunter's relatives; six printed lines.
     *
     * The **causative** spelling of [pumpTargetPermanent] under a "may". English cannot put
     * [mayClause]'s generic wrapper in front of a clause that states its own subject — "you may
     * target creature gets …" is not a sentence — so Oracle reaches for "have" and de-inflects the
     * verb with it ("gets" → "get"). That inflection lives *inside* the wrapped clause, where a
     * slot cannot reach it, so the causative cannot be a spelling of the wrapper and has to be
     * written at the clause's own call site. It is the same printed-shape fact [mayWrap]
     * records for "You **may** gain 3 life", and the same shape [Amounts]' `mayHaveTargetSuffer`
     * already writes for the two causatives it counted.
     *
     * Singular rows only, for [animateTargetPermanent]'s reason: the plural causative Oracle prints
     * is "you may have **each** creature …", which names a group rather than several targets.
     */
    private val mayPumpTargetPermanent: List<Phrase<CardScript>> =
        Targets.singularQuantifiers.map { quantifier ->
            fun scriptFor(modifiers: Pair<Int, Int>, filter: GameObjectFilter) = CardScript(
                spellEffect = Effects.May(
                    quantifier.effectOver { Effects.ModifyStats(modifiers.first, modifiers.second, it) },
                ),
                targetRequirements = listOf(quantifier.requirement(1, filter)),
            )
            phrase(
                quantifier.splice("you may have {q}target {filter} get {mod} until end of turn"),
                name = "may pump, ${quantifier.name}",
            ) {
                slot("filter", Filters.filter)
                slot("mod", Primitives.statModifiers)
                build { scriptFor(it.value("mod"), it.value("filter")) }
                match { script ->
                    val gated = script.spellEffect as? GatedEffect ?: return@match null
                    if (gated.gate !is Gate.MayDecide) return@match null
                    val modifiers = fixedModifiers(quantifier.memberOf(gated.then)) ?: return@match null
                    val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                    val filter = Targets.targetedFilter(requirement) ?: return@match null
                    if (script != scriptFor(modifiers, filter)) return@match null
                    bind("filter" to filter, "mod" to modifiers)
                }
            }
        }

    /**
     * "Until end of turn, target creature becomes a blue Serpent with base power and toughness
     * 5/5." — the **animate**, and the first rule of the band [Durations] named when it measured
     * what sits behind the fronted duration (54 lines animate a permanent into a creature).
     *
     * It is [pumpTargetPermanent]'s shape with a different payload, and it takes
     * [Targets.singularQuantifiers] for that family's stated reason: Oracle's plural here is "each
     * creature target player controls becomes …" (Polymorphist's Jest), which names a *group* rather
     * than several targets, so the plural rows would read a group model as this one.
     *
     * The duration is the template's, with [frontedDuration] supplying the spelling 14 of the 17
     * printed lines actually use — trailing stays canonical because it is corpus-wide canonical, and
     * this rule inherits that decision rather than re-taking it per family.
     *
     * ### It sets characteristics; it doesn't make a creature
     *
     * The printed payload is "a Frog", not "a Frog **creature**": the permanent's card types are left
     * alone (Omnibian's ruling), so a target that stops being a creature later in the turn stays a
     * noncreature. `Effects.BecomeCreature` also adds the creature type, which would keep it one, so
     * the model is the retype, recolour and base-P/T composition Turn to Frog is written with.
     *
     * ### Two slots are singular on purpose, and it is a `Set` ordering finding
     *
     * The retype carries `subtypes: Set<String>` and the recolour `colors: Set<String>`, and a
     * set has no order for a printer to recover. For one member that costs nothing; for two, Oracle
     * prints "a blue **Dragon Illusion**" (Dance of the Skywise) and nothing in the model says which
     * word leads. [Tokens] settles the same question for *colours* — WUBRG is the printed order and
     * [Color]'s declaration order is WUBRG — but there is no such order for creature types, so this
     * rule reads exactly one of each and a multi-type animate declines. That is the honest verdict:
     * the reading exists and the *spelling* is underdetermined, which is a decline rather than a
     * guess. Colour reuses one leaf rather than [Tokens]' run for the same reason the count is
     * singular — the corpus prints no two-colour animate — and widening it is one row the day it does.
     *
     * ### The colour clause is a layer with an empty row
     *
     * "becomes a **blue** Serpent" and "becomes a Dragon" are one sentence with and without a colour,
     * and the second simply has no recolour step (the permanent keeps its own colours). So the clause is an axis of the shape with an absent row, not template text — the
     * omissible-modifier test in `AGENTS.md`, whose *yes, no* answer makes it a row of a shared layer.
     *
     * ### What is deliberately not here
     *
     * Every other rider Oracle prints on this sentence is a **different model field**, and each is a
     * row of this shape the day it is written rather than something to approximate now: "loses all
     * abilities" (Turn // Burn), "and gains flying" (Mordenkainen's Polymorph, a keyword grant), "in
     * addition to its other types" (Halsin, an additive subtype rather than a replacing one). A template that quietly
     * dropped any of them would read a different card; the reconstruct-and-compare in `match` is what
     * makes the omission a decline instead.
     */
    private val animateTargetPermanent: List<Phrase<CardScript>> =
        Targets.singularQuantifiers.flatMap { quantifier ->
            listOf(true, false).map { coloured ->
                fun scriptFor(
                    count: Int,
                    filter: GameObjectFilter,
                    colour: Color?,
                    type: Subtype,
                    stats: Pair<Int, Int>,
                ) = CardScript(
                    spellEffect = quantifier.effectOver {
                        Effects.Composite(
                            listOfNotNull(
                                Effects.SetCreatureSubtypes(setOf(type.value), it, Duration.EndOfTurn),
                                colour?.let { c -> Effects.ChangeColor(it, setOf(c), Duration.EndOfTurn) },
                                Effects.SetBasePowerAndToughness(
                                    stats.first, stats.second, it, Duration.EndOfTurn
                                ),
                            )
                        )
                    },
                    targetRequirements = listOf(quantifier.requirement(count, filter)),
                )
                val colourWord = if (coloured) "{colour} " else ""
                val template = quantifier.splice(
                    "{q}target {filter} becomes a $colourWord{type} with base power and " +
                        "toughness {p}/{t} until end of turn"
                )
                phrase(
                    template,
                    name = "animate, ${quantifier.name}" + if (coloured) " (coloured)" else "",
                ) {
                    frontedDuration()
                    if (quantifier.counted) slot(Targets.COUNT_SLOT, Cardinals.word)
                    slot("filter", Filters.filter)
                    if (coloured) slot("colour", Primitives.color)
                    slot("type", Primitives.creatureSubtype)
                    slot("p", Primitives.cardinal)
                    slot("t", Primitives.cardinal)
                    build {
                        scriptFor(
                            if (quantifier.counted) it.int(Targets.COUNT_SLOT) else 1,
                            it.value("filter"),
                            if (coloured) it.value<Color>("colour") else null,
                            it.value("type"),
                            it.int("p") to it.int("t"),
                        )
                    }
                    match { script ->
                        val steps = (quantifier.memberOf(script.spellEffect) as? CompositeEffect)?.effects
                            ?: return@match null
                        val retype = steps.firstOrNull() as? SetCreatureSubtypesEffect ?: return@match null
                        val base = steps.last() as? SetBaseStatsEffect ?: return@match null
                        val colour = steps.filterIsInstance<ChangeColorEffect>().singleOrNull()?.colors?.singleOrNull()
                            ?.let { name -> Color.entries.firstOrNull { it.name == name } }
                        if (coloured != (colour != null)) return@match null
                        val type = retype.subtypes.singleOrNull() ?: return@match null
                        val power = (base.power as? DynamicAmount.Fixed)?.amount ?: return@match null
                        val toughness = (base.toughness as? DynamicAmount.Fixed)?.amount
                            ?: return@match null
                        val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                        val filter = Targets.targetedFilter(requirement) ?: return@match null
                        val count = if (quantifier.counted) requirement.count else 1
                        if (quantifier.counted && !Cardinals.spellable(count)) return@match null
                        if (script != scriptFor(count, filter, colour, Subtype(type), power to toughness)) {
                            return@match null
                        }
                        bind(
                            Targets.COUNT_SLOT to count,
                            "filter" to filter,
                            "colour" to colour,
                            "type" to Subtype(type),
                            "p" to power,
                            "t" to toughness,
                        )
                    }
                }
            }
        }

    /**
     * "Put a +1/+1 counter on target creature.", "Put two -1/-1 counters on target Sliver you
     * control." — the counter verb over a noun phrase this clause chooses.
     *
     * ### Two rules for one verb, because English has two quantities
     *
     * The singular carries no number at all — its quantity *is* the article, which
     * [Primitives.singularCounterKind] owns — and the plural takes [Cardinals.word], which starts at
     * two. Disjoint domains, so one printed form per model and nothing for the printer to choose:
     * the same split [drawOne] and [drawMany] are, for the same reason, and the reason neither may
     * borrow the other's leaf.
     *
     * ### The quantifier, but only its singular rows
     *
     * Both rules take [Targets.singularQuantifiers] rather than the whole table — 19 printed lines
     * ("Put a +1/+1 counter on up to one target creature.", Essence Capture, Scale the Heights,
     * Winterthorn Blessing) — because this sentence's plural is not a plural noun. Oracle writes it
     * "put a +1/+1 counter on **each of** up to two target creatures", which is the distribute
     * sentence and its own family; taking the plural rows here would read a distribute model as this
     * one. That subset is a declaration with a reason, not an omission, and the reason lives in
     * [Targets.singularQuantifiers] beside the other sentence that needs it.
     *
     * The count is a **word** here and a numeral in [damageToTargetPermanent] two rules up. That is
     * not an inconsistency to tidy: Oracle spells a quantity of counters as a word ("put two +1/+1
     * counters") and a quantity of damage or life as a numeral ("deals 2 damage"), and the two
     * conventions live in the same sentence often enough that a rule using the wrong one would fail
     * to read the cards it was written for.
     */
    private val putCountersOnTargetPermanent: List<Phrase<CardScript>> =
        Targets.singularQuantifiers.flatMap { quantifier ->
            fun scriptFor(kind: CounterType, count: Int, filter: GameObjectFilter) = CardScript(
                spellEffect = Effects.AddCounters(kind, count, Targets.bound()),
                targetRequirements = listOf(quantifier.requirement(1, filter)),
            )
            fun dynamicScriptFor(kind: CounterType, amount: DynamicAmount, filter: GameObjectFilter) = CardScript(
                spellEffect = Effects.AddDynamicCounters(kind, amount, Targets.bound()),
                targetRequirements = listOf(quantifier.requirement(1, filter)),
            )
            fun rule(template: String, name: String, quantity: Phrase<*>?) =
                phrase(quantifier.splice(template), name = "$name, ${quantifier.name}") {
                    slot("kind", if (quantity == null) Primitives.singularCounterKind else Primitives.counterKind)
                    if (quantity != null) slot("n", quantity)
                    slot("filter", Filters.filter)
                    build {
                        scriptFor(it.value("kind"), if (quantity == null) 1 else it.int("n"), it.value("filter"))
                    }
                    match { script ->
                        val (kind, count) = countersAdded(script.spellEffect, Targets.bound()) ?: return@match null
                        if (quantity == null && count != 1) return@match null
                        if (quantity != null && !(count >= 2 && Cardinals.spellable(count))) return@match null
                        val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                        val filter = Targets.targetedFilter(requirement) ?: return@match null
                        if (script != scriptFor(kind, count, filter)) return@match null
                        bind("kind" to kind, "n" to count, "filter" to filter)
                    }
                }
            // `{n}` is the counter count and the quantifier spells no count of its own here — these
            // are the singular rows only, for the reason [Targets.singularQuantifiers] gives — so the
            // two numbers never collide in one template.
            // The count named by a trailing clause instead of by a number word — one rule, both of
            // Oracle's spellings, over the SDK's dynamic counter effect. The bare "X" row is *not*
            // here: [Amounts.namesX] says why a lifted clause may not read the announced X.
            fun definedRule() = phrase<CardScript>(
                quantifier.splice("put X {kind} counters on {q}target {filter}${Amounts.WHERE_X}"),
                name = "put a counted number of counters on a target, ${quantifier.name}",
            ) {
                definedByCount()
                slot("kind", Primitives.counterKind)
                slot("filter", Filters.filter)
                slot("amount", Amounts.count)
                build {
                    val amount = it.value<DynamicAmount>("amount")
                    if (!Amounts.namesX(amount)) null
                    else dynamicScriptFor(it.value("kind"), amount, it.value("filter"))
                }
                match { script ->
                    val (kind, amount) =
                        dynamicCountersAdded(script.spellEffect, Targets.bound()) ?: return@match null
                    if (!Amounts.namesX(amount)) return@match null
                    val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                    val filter = Targets.targetedFilter(requirement) ?: return@match null
                    if (script != dynamicScriptFor(kind, amount, filter)) return@match null
                    bind("kind" to kind, "amount" to amount, "filter" to filter)
                }
            }
            listOf(
                rule("put {kind} counter on {q}target {filter}", "put a counter on a target", null),
                rule("put {n} {kind} counters on {q}target {filter}", "put counters on a target", Cardinals.word),
                definedRule(),
            )
        }

    /**
     * "Target creature gains flying until end of turn.", "…gains trample and lifelink until end of
     * turn." — the pump rule's keyword sibling, over [Keywords.keywordRun] rather than one keyword.
     *
     * One grant is the bare effect and several are a composite, which is not a special case but the
     * SDK's own shape: `CompositeEffect` means "these effects, in order", and a list of one has
     * nothing to sequence. Reading it the other way would print every single-keyword card's model as
     * a one-element composite and disagree with every hand-written card that spells it.
     *
     * The **third** family to slot [Targets.quantifiers], and the one that shows what the table was
     * for: its plural changes only the noun and the verb's agreement, so it is the same rows the pump
     * takes — "Any number of target creatures each gain double strike until end of turn." (Phalanx
     * Formation), "Up to one target creature you control gains protection from each of your opponents
     * until end of turn." (Courageous Resolve).
     */
    private val grantToTargetPermanent: List<Phrase<CardScript>> = Targets.quantifiers.map { quantifier ->
        fun scriptFor(count: Int, keywords: List<Keyword>, filter: GameObjectFilter) = CardScript(
            spellEffect = quantifier.effectOver { grants(keywords, it) },
            targetRequirements = listOf(quantifier.requirement(count, filter)),
        )
        // "gains" for one and "each gain" for several — the same agreement the pump sentence carries,
        // one verb over.
        val template = quantifier.splice(
            if (quantifier.plural) {
                "{q}target {filter} each gain {kws} until end of turn"
            } else {
                "{q}target {filter} gains {kws} until end of turn"
            }
        )
        phrase(template, name = "grant keywords to a target, ${quantifier.name}") {
            frontedDuration()
            if (quantifier.counted) slot(Targets.COUNT_SLOT, Cardinals.word)
            slot("filter", if (quantifier.plural) Filters.plural else Filters.filter)
            slot("kws", Keywords.keywordRun)
            build {
                scriptFor(
                    if (quantifier.counted) it.int(Targets.COUNT_SLOT) else 1,
                    it.value("kws"),
                    it.value("filter"),
                )
            }
            match { script ->
                val keywords = grantedKeywords(quantifier.memberOf(script.spellEffect)) ?: return@match null
                val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                val filter = Targets.targetedFilter(requirement) ?: return@match null
                val count = if (quantifier.counted) requirement.count else 1
                if (quantifier.counted && !Cardinals.spellable(count)) return@match null
                if (script != scriptFor(count, keywords, filter)) return@match null
                bind(Targets.COUNT_SLOT to count, "filter" to filter, "kws" to keywords)
            }
        }
    }

    /**
     * "[Target] creature [you control] gains protection from the color of your choice until end of
     * turn." — the colour is chosen on resolution, so the grant is `ChooseColorThen` around
     * `GrantProtectionFromChosenColor`, the one spelling all of its hand-written cards share. Shared
     * with [SelfSteps.retargetable], whose row reads the same sentence of the source or an anaphor.
     */
    internal fun protectionFromChosenColor(target: EffectTarget): Effect =
        Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(target))

    /**
     * The target side of [protectionFromChosenColor], over the **singular** quantifiers only: a
     * plural "each gain protection from the color of your choice" is one choice for every target,
     * which a per-target iteration around the choice would not say.
     */
    private val protectionFromChosenColorToTarget: List<Phrase<CardScript>> =
        Targets.quantifiers.filterNot { it.plural || it.counted }.map { quantifier ->
            fun scriptFor(filter: GameObjectFilter) = CardScript(
                spellEffect = quantifier.effectOver(::protectionFromChosenColor),
                targetRequirements = listOf(quantifier.requirement(1, filter)),
            )
            phrase(
                quantifier.splice("{q}target {filter} gains protection from the color of your choice until end of turn"),
                name = "grant protection from a chosen color to a target, ${quantifier.name}",
            ) {
                slot("filter", Filters.filter)
                build { scriptFor(it.value("filter")) }
                match { script ->
                    val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                    val filter = Targets.targetedFilter(requirement) ?: return@match null
                    if (script != scriptFor(filter)) return@match null
                    bind("filter" to filter)
                }
            }
        }

    /**
     * "Target creature gets +3/+3 and gains flying until end of turn." — Angelic Blessing.
     *
     * One sentence, one target, **two** effects, which is why it is a rule of its own rather than a
     * [sequence]: the second clause has no subject of its own in the text, and the model shares one
     * requirement between the two effects. [Statics.pumpAndKeyword] is the same shape on the static
     * side, and the answer is the same — the model is already right, and what a compound SDK type
     * would buy is nothing.
     *
     * The **fourth** family to slot [Targets.quantifiers], and where the plural rows actually pay:
     * every quantified line the corpus prints for this sentence is plural — "Up to two target
     * creatures each get +1/+1 and gain lifelink until end of turn." (Cutthroat Maneuver, Coordinated
     * Assault, Press the Advantage), "Any number of target creatures each get +2/+0 and gain trample
     * until end of turn." (Rouse the Mob, Ajani's Presence, Aerial Formation). The whole compound
     * goes inside the iteration, because both halves are per-target: [effectOver] wraps the composite
     * rather than composing two iterations.
     *
     * The second verb does *not* take "each" — Oracle writes "each get +1/+1 and **gain** lifelink",
     * the adverb attaching once to the pair.
     */
    private val pumpAndGrantTarget: List<Phrase<CardScript>> = statChanges.flatMap { change ->
        Targets.quantifiers.map { quantifier -> pumpAndGrantTarget(change, quantifier) }
    }

    private fun pumpAndGrantTarget(change: StatChange, quantifier: Targets.Quantifier): Phrase<CardScript> {
        fun scriptFor(
            count: Int,
            modifiers: Pair<Int, Int>,
            keywords: List<Keyword>,
            filter: GameObjectFilter,
        ) = CardScript(
            spellEffect = quantifier.effectOver { target ->
                Effects.Composite(
                    listOf(change.effect(modifiers, target)) +
                        keywords.map { Effects.GrantKeyword(it, target) }
                )
            },
            targetRequirements = listOf(quantifier.requirement(count, filter)),
        )
        val template = quantifier.splice(
            if (quantifier.plural) {
                "{q}target {filter} ${change.plural} and gain {kws} until end of turn"
            } else {
                "{q}target {filter} ${change.singular} and gains {kws} until end of turn"
            }
        )
        return phrase(template, name = "pump and grant keywords to a target, ${quantifier.name}${change.tag}") {
            frontedDuration()
            if (quantifier.counted) slot(Targets.COUNT_SLOT, Cardinals.word)
            slot("filter", if (quantifier.plural) Filters.plural else Filters.filter)
            slot("mod", change.leaf)
            slot("kws", Keywords.keywordRun)
            build {
                scriptFor(
                    if (quantifier.counted) it.int(Targets.COUNT_SLOT) else 1,
                    it.value("mod"),
                    it.value("kws"),
                    it.value("filter"),
                )
            }
            match { script ->
                val member = quantifier.memberOf(script.spellEffect)
                val effects = (member as? CompositeEffect)?.effects ?: return@match null
                val modifiers = change.read(effects.firstOrNull()) ?: return@match null
                val keywords = grantedKeywords(effects.drop(1)) ?: return@match null
                val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                val filter = Targets.targetedFilter(requirement) ?: return@match null
                val count = if (quantifier.counted) requirement.count else 1
                if (quantifier.counted && !Cardinals.spellable(count)) return@match null
                if (script != scriptFor(count, modifiers, keywords, filter)) return@match null
                bind(
                    Targets.COUNT_SLOT to count,
                    "filter" to filter,
                    "mod" to modifiers,
                    "kws" to keywords,
                )
            }
        }
    }

    /**
     * "Destroy target nonblack creature. It can't be regenerated." — Skinthinner, Deathmark Prelate.
     *
     * Two printed sentences and one rule, for [destroyAllNoRegenerate]'s reason: `noRegenerate` is a
     * *marker effect placed before the destroy* rather than a second sentence's worth of behaviour,
     * so there is nothing for [sequenceClause] to split and the order in the model is the reverse of
     * the order in the text. `Effects.Destroy(target, noRegenerate = true)` composes exactly that
     * pair, which is why this goes through the facade rather than assembling it.
     */
    private val destroyTargetNoRegenerate: Phrase<CardScript> = run {
        fun scriptFor(filter: GameObjectFilter) = CardScript(
            spellEffect = Effects.Destroy(Targets.bound(), noRegenerate = true),
            targetRequirements = listOf(Targets.permanent(filter)),
        )
        phrase("destroy target {filter}. it can't be regenerated", name = "destroy target without regeneration") {
            slot("filter", Filters.filter)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                val filter = Targets.permanentFilter(requirement) ?: return@match null
                if (script != scriptFor(filter)) return@match null
                bind("filter" to filter)
            }
        }
    }

    /**
     * "Destroy that creature." / "Destroy that creature. It can't be regenerated." — Vampire Slayer,
     * East-Mark Cavalier, Dripping Dead, Phage, Toxin Sliver.
     *
     * "That creature" here is the creature the *trigger* named, not a target the spell chose, which
     * is a third anaphor beside [SelfSteps]' "it" and [Continuations]' "that creature": the sentence
     * follows "Whenever ~ deals damage to a Vampire", and the model says
     * `EffectTarget.TriggeringEntity`. It is reachable as an ordinary first clause because it
     * introduces nothing — the trigger already did — and it cannot collide with [Continuations],
     * which is only reachable from a *later* clause position.
     *
     * The regeneration rider is the **row axis**, not template text, and it is `AGENTS.md`'s *yes,
     * yes* case: Oracle prints the sentence without the clause, and the SDK carries a distinct value
     * for the version that has it (`Effects.Destroy(noRegenerate = …)`, which composes the destroy
     * with the CR 701.15 shield in one facade call). So the two spellings are two rows of one shape
     * over disjoint models rather than one rule with an optional tail — which is what the bare form
     * needed, because a template that spelled the rider could not read "Destroy that creature." at
     * all. It is the same defect shape the `.` band named, caught before it was frozen.
     */
    private fun destroyTriggering(noRegenerate: Boolean): Phrase<CardScript> {
        val rider = if (noRegenerate) ". it can't be regenerated" else ""
        val tag = if (noRegenerate) " without regeneration" else ""
        val script = CardScript(
            spellEffect = Effects.Destroy(EffectTarget.TriggeringEntity, noRegenerate = noRegenerate)
        )
        return phrase(
            "destroy that creature$rider",
            name = "destroy the triggering creature$tag",
        ) {
            build { script }
            match { if (it == script) bind() else null }
        }
    }

    /**
     * "Sacrifice a permanent.", "Sacrifice a land." — the controller sacrifices, with no target.
     *
     * `SacrificeEffect` carries no player at all: the ability's controller is the one who
     * sacrifices, which is what the bare imperative means. `Effects.Sacrifice(filter, 1, target)` is
     * a *different* type (`ForceSacrificeEffect`) naming a player, and the two are a "one concept,
     * two spellings" pair the corpus is split over — Drinker of Sorrow writes the first and Goblin
     * Firebug the second. The grammar emits the one whose model says what the sentence says and lets
     * the differential report the rest, per the module's rule for two SDK spellings.
     */
    private val sacrificeFiltered: Phrase<CardScript> = run {
        fun scriptFor(filter: GameObjectFilter) = CardScript(spellEffect = SacrificeEffect(filter))
        phrase("sacrifice {filter}", name = "sacrifice a permanent") {
            slot("filter", Filters.indefinite)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val effect = script.spellEffect as? SacrificeEffect ?: return@match null
                if (script != scriptFor(effect.filter)) return@match null
                bind("filter" to effect.filter)
            }
        }
    }

    /**
     * "Sacrifice any number of creatures." — the effect-position sibling of [VariableCosts], and a
     * *third* SDK spelling of the same English.
     *
     * `SacrificeEffect.any` is the field, and it is not `VariablePermanents`: a cost is paid on
     * announcement and publishes its count as X (CR 601.2b), while this happens on resolution and
     * publishes nothing — which is exactly why the payoff clauses differ. "Sacrifice any number of
     * creatures**:** …" names X; "Sacrifice any number of creatures**.** You gain 3 life for each
     * creature sacrificed this way." names a *collection*, and that collection is the vocabulary
     * this grammar still has no reading for. So this row is the sentence's first half and the
     * second half declines, which is the honest split rather than reading one as the other.
     *
     * "other" is the row [Costs] spells the same way, and the noun is [Filters.pluralSubject]
     * because `SacrificeEffect` holds no controller predicate — CR 701.17a already restricts a
     * sacrifice to what you control.
     */
    private fun sacrificeAnyNumber(excludeSource: Boolean): Phrase<CardScript> {
        fun scriptFor(filter: GameObjectFilter) = CardScript(
            spellEffect = SacrificeEffect(filter, any = true, excludeSource = excludeSource)
        )
        val other = if (excludeSource) "other " else ""
        val otherName = if (excludeSource) " excluding the source" else ""
        return phrase(
            "sacrifice any number of $other{filter}",
            name = "sacrifice a chosen number of permanents$otherName",
        ) {
            slot("filter", Filters.pluralSubject)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val effect = script.spellEffect as? SacrificeEffect ?: return@match null
                if (!effect.any || effect.excludeSource != excludeSource) return@match null
                if (script != scriptFor(effect.filter)) return@match null
                bind("filter" to effect.filter)
            }
        }
    }

    /**
     * Who a forced sacrifice names, and how the script says so — one row per printed subject.
     *
     * A row rather than a player slot, for the reason [Steps]' life-loss rules give: "each player",
     * "each opponent", "target player" and "target opponent" are four printed sentences, and the
     * targeted pair carry a `TargetRequirement` the named pair must not have. A slot would let one
     * rule print all four and leave the targeting undetermined by the model.
     */
    private data class SacrificeSubject(
        val surface: String,
        val target: EffectTarget,
        val targets: List<com.wingedsheep.sdk.scripting.targets.TargetRequirement>,
    )

    private val sacrificeSubjects: List<SacrificeSubject> = listOf(
        SacrificeSubject("each player", EffectTarget.PlayerRef(Player.Each), emptyList()),
        SacrificeSubject("each opponent", EffectTarget.PlayerRef(Player.EachOpponent), emptyList()),
        SacrificeSubject("target player", Targets.bound(), listOf(Targets.player())),
        SacrificeSubject("target opponent", Targets.bound(), listOf(Targets.opponent())),
    )

    /**
     * "Each player sacrifices a creature of their choice.", "Target player sacrifices two creatures
     * of their choice." — the sacrifice a sentence makes *someone else* perform.
     *
     * ### A different SDK type from [sacrificeFiltered], because it is a different sentence
     *
     * The bare imperative "Sacrifice a creature." names nobody and builds `SacrificeEffect`, whose
     * KDoc above explains why. This family names a player, which is `ForceSacrificeEffect` — the
     * type `Effects.Sacrifice(filter, count, target)` builds. The two are the "one concept, two
     * spellings" pair that rule already records; what makes them separable here is that the printed
     * subject is *present*, so no reading has to choose.
     *
     * ### "of their choice" is not a slot and not optional
     *
     * CR 701.17a already says the sacrificing player chooses, so the phrase adds nothing to the
     * model — but Oracle prints it on all but a handful of the 83 cards in this family, and the
     * exceptions ("each opponent sacrifices an artifact") say something narrower the model cannot
     * hold either. So it is template text, and the cards that omit it decline rather than round-trip
     * through a sentence they do not print. That is [Steps]' own test for freezing a word: Oracle
     * prints the sentence without it, but the SDK has *no distinct value* for the version that has
     * it, so the bare form is not a row of this shape — it is a card whose reading is still open.
     *
     * ### The causative is a second surface on the same row, not an `alsoSpelled`
     *
     * "You may have target opponent **sacrifice** a creature of their choice." is the same sacrifice
     * behind a consent gate, and English marks the gate by moving the subject inside "have" and
     * dropping the verb's agreement. An `alsoSpelled` cannot carry it: that mechanism shares the
     * row's `build`, and this model is `Effects.May(ForceSacrificeEffect(…))` rather than the bare
     * effect. So it is a parameter on the row — two printed words and one wrapper — which is
     * [mayWrap]'s argument for the "may gain life" contraction applied to a whole script.
     *
     * The wrapped model is *also* reachable by composition, as [mayClause] over the plain row, which
     * would print the sentence "you may target opponent sacrifices a creature of their choice" that
     * no card carries. It never wins: `nonAnaphoric` precedes `mayClause` in [simpleClause], and
     * `OneOfPhrase.unparse` takes the first canonical branch that can print. `StepsTest` asserts the
     * printed form so that ordering is a checked fact rather than an accident.
     *
     * @param count null spells the singular through [Filters.indefinite], which carries the article;
     *   a phrase spells the plural, over [Filters.plural].
     * @param causative the "you may have … sacrifice" surface and its `Effects.May` wrapper.
     */
    private fun forcedSacrifice(
        subject: SacrificeSubject,
        count: Phrase<Int>?,
        countName: String,
        causative: Boolean = false,
    ): Phrase<CardScript> {
        fun bare(filter: GameObjectFilter, n: Int) = CardScript(
            spellEffect = Effects.Sacrifice(filter, n, subject.target),
            targetRequirements = subject.targets,
        )
        fun scriptFor(filter: GameObjectFilter, n: Int): CardScript {
            val script = bare(filter, n)
            return if (causative) wrap(script) { Effects.May(it) } ?: script else script
        }
        val counted = if (count == null) "" else "{n} "
        // English's causative rewrite: the subject moves inside "you may have …" and the finite verb
        // becomes the bare infinitive. Two printed words differ; the rest of the row is unchanged.
        val template = if (causative) {
            "you may have ${subject.surface} sacrifice $counted{filter} of their choice"
        } else {
            "${subject.surface} sacrifices $counted{filter} of their choice"
        }
        val nameSubject = if (causative) "you may have ${subject.surface}" else subject.surface
        return phrase(template, name = "$nameSubject sacrifices $countName") {
            if (count != null) slot("n", count)
            slot("filter", if (count == null) Filters.indefinite else Filters.plural)
            build { bindings ->
                scriptFor(bindings.value("filter"), if (count == null) 1 else bindings.int("n"))
            }
            match { script ->
                val inner = if (causative) unwrapMay(script) ?: return@match null else script
                val effect = inner.spellEffect as? ForceSacrificeEffect ?: return@match null
                if (count == null) {
                    if (effect.count != 1) return@match null
                } else {
                    if (effect.count < 2 || !Cardinals.spellable(effect.count)) return@match null
                }
                if (script != scriptFor(effect.filter, effect.count)) return@match null
                if (count == null) bind("filter" to effect.filter)
                else bind("n" to effect.count, "filter" to effect.filter)
            }
        }
    }

    /**
     * [wrap]'s inverse for a bare "you may" gate: the script under the decision, or null when the
     * top-level effect is not exactly one.
     *
     * The same test [mayUnwrap] makes on an amount, lifted to the whole script — a `GatedEffect`
     * whose gate is `Gate.MayDecide` *and* which equals `Effects.May(its own consequence)`, so a gate
     * carrying anything extra (an `otherwise` branch, a cost) declines rather than reading as a
     * plain may.
     */
    private fun unwrapMay(script: CardScript): CardScript? {
        val gated = script.spellEffect as? GatedEffect ?: return null
        if (gated.gate !is Gate.MayDecide || gated != Effects.May(gated.then)) return null
        return script.copy(spellEffect = gated.then)
    }

    /**
     * "…sacrifices **that many** creatures of their choice." — the same family with its count taken
     * from a number the *previous sentence* announced.
     *
     * ### Why this is a separate instantiation rather than a third count row
     *
     * "that many" denotes `DynamicAmount.XValue`, and a bare `XValue` is only a legal reading where
     * the resolution context provably carries one — the argument [Amounts.namesX] states, and the
     * reason the chosen-count band left "for each counter removed this way" unwritten. Registered at
     * [step] this rule would read "that many" with no antecedent in sight, round-trip perfectly, and
     * mean whatever X happened to be. So it is offered only from [announcedNumberThen], whose own
     * template contains the sentence that announces the number — the position-scoped instantiation
     * `SelfSteps.retargetable` takes for the anaphors, applied to a count instead of a subject.
     */
    private fun forcedSacrificeThatMany(subject: SacrificeSubject): Phrase<CardScript> {
        fun scriptFor(filter: GameObjectFilter) = CardScript(
            spellEffect = Effects.Sacrifice(filter, DynamicAmount.XValue, subject.target),
            targetRequirements = subject.targets,
        )
        return phrase(
            "${subject.surface} sacrifices that many {filter} of their choice",
            name = "${subject.surface} sacrifices the announced number",
        ) {
            slot("filter", Filters.plural)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val effect = script.spellEffect as? ForceSacrificeEffect ?: return@match null
                if (effect.dynamicCount != DynamicAmount.XValue) return@match null
                if (script != scriptFor(effect.filter)) return@match null
                bind("filter" to effect.filter)
            }
        }
    }

    /**
     * "Choose a number between 0 and 13. Each player sacrifices that many creatures of their
     * choice." — By Invitation Only, and the only sentence in the corpus that announces a number for
     * a later clause to spend.
     *
     * ### The two sentences are one rule because the scope is
     *
     * `ChooseNumberThenEffect` is a combinator: it prompts, stamps the answer onto the resolution
     * context as X, and runs its inner effect once. The printed English says the same thing with a
     * full stop, so the payload is a *slot* — but it is a slot over the announced-count
     * instantiations only, never over [step]. Splitting the line into two independent rules would
     * make "that many" readable anywhere, which is the reversible-but-wrong class in one clause;
     * keeping them in one template is what makes the antecedent visible to the grammar.
     *
     * The bounds are slots because the model carries both and nothing else in the sentence does.
     * They are [Primitives.cardinal] rather than [Cardinals.word] because Oracle writes them as
     * digits here — "between 0 and 13" — which is the same split [Cardinals] states for keyword
     * parameters.
     */
    private val announcedNumberThen: Phrase<CardScript> = run {
        val payload = oneOf(
            "a step spending an announced number",
            sacrificeSubjects.map { forcedSacrificeThatMany(it) },
        )
        fun scriptFor(inner: CardScript, min: Int, max: Int): CardScript? {
            val effect = inner.spellEffect ?: return null
            return inner.copy(
                spellEffect = Effects.ChooseNumberThen(
                    then = effect,
                    minValue = min,
                    maxValue = max,
                    prompt = "Choose a number between $min and $max",
                )
            )
        }
        phrase("choose a number between {min} and {max}. {payload}", name = "announce a number, then act") {
            slot("min", Primitives.cardinal)
            slot("max", Primitives.cardinal)
            slot("payload", payload)
            build { scriptFor(it.value("payload"), it.int("min"), it.int("max")) }
            match { script ->
                val choose = script.spellEffect as? ChooseNumberThenEffect ?: return@match null
                val inner = script.copy(spellEffect = choose.then)
                val max = (choose.maxValue as? DynamicAmount.Fixed)?.amount ?: return@match null
                if (script != scriptFor(inner, choose.minValue, max)) return@match null
                bind("min" to choose.minValue, "max" to max, "payload" to inner)
            }
        }
    }

    /** "You lose the game." / "That player loses the game." — Phage the Untouchable, both halves. */
    private fun losesTheGame(template: String, name: String, player: EffectTarget): Phrase<CardScript> {
        val script = CardScript(spellEffect = Effects.LoseGame(player))
        return phrase(template, name = name) {
            build { script }
            match { if (it == script) bind() else null }
        }
    }

    /**
     * "Tap or untap target permanent." — Pestermite, Niblis of the Breath, Coral Trickster, and 41
     * more lines whose verb is a *choice between two verbs* rather than a verb of its own.
     *
     * The SDK has no "tap or untap" effect and should not grow one: `TapUntapEffect` carries the
     * direction as a `Boolean`, and the choice between two fixed actions is what `ModalEffect`
     * already spells. Three hand-written cards had converged on this shape before the grammar
     * reached it — Sewer Veillance Cam, Granite Witness, and Jolt's relatives — so the row here is
     * the corpus' own idiom rather than a reading invented for it.
     *
     * `countsAsModalSpell = false` is the load-bearing argument, and it is why this cannot collide
     * with [Modal]'s "Choose one —" rule in either direction: that rule builds `chooseOne`, whose
     * flag defaults to `true`, so the two models are never equal and neither rule can print the
     * other's. The flag is also the truth about the card — CR 700.2 modality is a property of the
     * *spell*, and "tap or untap" is a choice made on resolution, so nothing here may set it.
     *
     * The [Mode] descriptions are left to the SDK's own default (`effect.description`). They are
     * presentation, dropped by the differential before it compares, and inventing a noun for them
     * here would put a string in the grammar that no printed text supports.
     */
    private fun tapOrUntap(target: EffectTarget): Effect = ModalEffect(
        modes = listOf(
            Mode.noTarget(TapUntapEffect(target, tap = true)),
            Mode.noTarget(TapUntapEffect(target, tap = false)),
        ),
        chooseCount = 1,
        countsAsModalSpell = false,
    )

    /**
     * The verbs [quantifiedPermanentSteps] is instantiated for — one entry, one rule per quantifier.
     *
     * The two verbs carrying a possessive past the noun spell their plural, and every other one is
     * the same string twice because the noun phrase is where its sentence ends.
     *
     * Declared before [permanentSteps] uses it, per the ordering rule [Primitives] states: object
     * initializers run in declaration order.
     */
    private val quantifiedPermanentStepFamilies: List<List<Phrase<CardScript>>> = listOf(
        quantifiedPermanentSteps("destroy {q}target {filter}", "destroy") { Effects.Destroy(it) },
        quantifiedPermanentSteps("regenerate {q}target {filter}", "regenerate") { RegenerateEffect(it) },
        quantifiedPermanentSteps("exile {q}target {filter}", "exile") { Effects.Exile(it) },
        // "Exile target creature an opponent controls until ~ leaves the battlefield." — the
        // Banisher Priest shape, 42 hand-written goldens. The effect is only the exile half; the
        // return is a second ability the card carries, which [Grammar]'s line rules add (see
        // `Grammar.withLinkedReturn`). Singular rows only: `ExileUntilLeavesEffect` takes one
        // target, and no card spells a plural exile-until-leaves through `ForEachTargetEffect`.
        quantifiedPermanentSteps(
            "exile {q}target {filter} until ${Normalizer.SELF} leaves the battlefield",
            "exile until this leaves",
            quantifiers = Targets.quantifiers.filterNot { it.plural },
        ) { Effects.ExileUntilLeaves(it) },
        quantifiedPermanentSteps("tap {q}target {filter}", "tap") { Effects.Tap(it) },
        quantifiedPermanentSteps("untap {q}target {filter}", "untap") { Effects.Untap(it) },
        quantifiedPermanentSteps("tap or untap {q}target {filter}", "tap or untap", effect = ::tapOrUntap),
        // "Target creature you control explores." / "… connives." — the keyword actions with the
        // target as their subject, the cast-time twin of `SelfSteps`' "{self} explores" rows.
        // Singular rows only: the verb agrees with one actor, and no card prints a plural.
        quantifiedPermanentSteps(
            "{q}target {filter} explores",
            "explores",
            quantifiers = Targets.quantifiers.filterNot { it.plural },
        ) { Effects.Explore(it) },
        // Connive also refuses the optional rows. An explore with no creature does nothing, but
        // `ConniveEffectExecutor` still draws and discards when its subject does not resolve (the
        // CR 701.50b last-known-information case), so "up to one target creature you control
        // connives" chosen with no target would loot anyway. Unstable Experiment guards it with a
        // `TargetMatchesFilter` gate; a bare `Connive` over an optional target is a different card.
        quantifiedPermanentSteps(
            "{q}target {filter} connives",
            "connives",
            quantifiers = Targets.quantifiers.filter {
                !it.plural && !it.requirement(1, GameObjectFilter.Creature).optional
            },
        ) { Effects.Connive(it) },
        quantifiedPermanentSteps(
            singular = "return {q}target {filter} to its owner's hand",
            name = "return to hand",
            plural = "return {q}target {filter} to their owners' hands",
            // Oracle prints the plural possessive both ways — "their owners' hands" 110 times and
            // "their owner's hand" 55 — so the minority is an alternate on this rule rather than a
            // rule of its own, sharing its `build` and never printing. Older cards (Scapegoat, Aether
            // Burst) carry the singular noun; `Combat.returnOneOrTwoTargets` still spells it whole.
            pluralAlternate = "return {q}target {filter} to their owner's hand",
        ) { Effects.ReturnToHand(it) },
        quantifiedPermanentSteps(
            singular = "put {q}target {filter} on top of its owner's library",
            name = "put on top of its library",
            plural = "put {q}target {filter} on top of their owners' libraries",
        ) { Effects.PutOnTopOfLibrary(it) },
    )

    /**
     * "Target creature doesn't untap during its controller's next untap step." — Dreamshackle Geist's
     * second mode, Exhaustion's cousins, and eight more targeted lines.
     *
     * The verb is a *grant*, not an action: the SDK spells the restriction as
     * `AbilityFlag.DOESNT_UNTAP` held for [Duration.UntilAfterAffectedControllersNextUntap], the one
     * duration keyed to the **affected** permanent's controller rather than to the source's. That
     * pairing is what the printed clause says twice — "its controller's" names whose untap step, and
     * "next" names which one — so both words are literal here and neither is a slot.
     *
     * A rule of its own rather than a row in [quantifiedPermanentStepFamilies], because the sentence
     * puts its object *before* the verb ("target creature doesn't untap …") where every row there
     * puts it after ("tap target creature"). The quantifier prefix would have to move with it, and
     * the ten cards printing this all print the bare singular.
     *
     * The sibling durations decline. "…during its controller's untap step" with no "next" is
     * [Duration]'s open-ended form and a different value; reading one as the other would be the
     * reversible-but-wrong class this module rules out.
     */
    private val doesntUntapTarget: Phrase<CardScript> = run {
        fun scriptFor(filter: GameObjectFilter) = CardScript(
            spellEffect = Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                Targets.bound(),
                Duration.UntilAfterAffectedControllersNextUntap(),
            ),
            targetRequirements = listOf(Targets.permanent(filter)),
        )
        phrase(
            "target {filter} doesn't untap during its controller's next untap step",
            name = "target doesn't untap next untap step",
        ) {
            slot("filter", Filters.filter)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val requirement = script.targetRequirements.singleOrNull() ?: return@match null
                val filter = Targets.permanentFilter(requirement) ?: return@match null
                if (script != scriptFor(filter)) return@match null
                bind("filter" to filter)
            }
        }
    }

    private val permanentSteps: List<Phrase<CardScript>> = listOf(
        destroyTargetNoRegenerate,
        doesntUntapTarget,
        destroyTriggering(noRegenerate = true),
        destroyTriggering(noRegenerate = false),
        sacrificeFiltered,
        sacrificeAnyNumber(excludeSource = false),
        sacrificeAnyNumber(excludeSource = true),
        announcedNumberThen,
        losesTheGame("you lose the game", "you lose the game", EffectTarget.Controller),
        losesTheGame(
            "that player loses the game",
            "the triggering player loses the game",
            EffectTarget.PlayerRef(Player.TriggeringPlayer),
        ),
    ) + sacrificeSubjects.flatMap {
        listOf(
            forcedSacrifice(it, count = null, countName = "one permanent"),
            forcedSacrifice(it, count = Cardinals.word, countName = "several permanents"),
        )
    } + listOf(
        // The causative, for the one subject Oracle prints it with — Predatory Nightstalker's
        // "you may have target opponent sacrifice a creature of their choice." The other three
        // subjects get no row: a rule that prints on zero cards is, in this file's own words, a
        // card whose reading is still open, and `each player` has no printed causative at all.
        forcedSacrifice(
            SacrificeSubject("target opponent", Targets.bound(), listOf(Targets.opponent())),
            count = null,
            countName = "one permanent",
            causative = true,
        ),
    ) + quantifiedPermanentStepFamilies.flatten()

    // ---------------------------------------------------------------------------------------
    // Whole groups — "Creatures you control get +1/+1", "Destroy all white creatures"
    // ---------------------------------------------------------------------------------------

    /**
     * The mass effects, which the SDK spells as one iteration over a `GroupFilter` with the
     * per-member effect written against [EffectTarget.IterationEntity].
     *
     * One shape, four surfaces, because English gives the same model four templates and the
     * difference between them is the *noun phrase*, not the verb: a bare plural subject ("Creatures
     * you control get …"), "all" plus a plural ("Destroy all white creatures"), and "each" plus a
     * singular ("deals 1 damage to each attacking creature"). Which one a card prints is a fact
     * about the sentence's shape rather than about the group, so the templates are enumerated and
     * the group filter is [Filters.plural] or [Filters.filter] slotted whole.
     *
     * `GroupFilter(filter)` and nothing else: `excludeSelf`, `excludeTarget`, a non-battlefield
     * scope and `noRegenerate` all say things these sentences do not, and the reconstruct-and-
     * compare refuses to print a value carrying any of them.
     */
    private fun groupStep(
        template: String,
        name: String,
        plural: Boolean,
        member: (EffectTarget) -> Effect,
    ): Phrase<CardScript> {
        fun scriptFor(filter: GameObjectFilter) = CardScript(
            spellEffect = Effects.ForEachInGroup(GroupFilter(filter), member(EffectTarget.IterationEntity)),
        )
        return phrase(template, name = name) {
            slot("filter", if (plural) Filters.plural else Filters.filter)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val filter = iteratedGroup(script.spellEffect) ?: return@match null
                if (script != scriptFor(filter)) return@match null
                bind("filter" to filter)
            }
        }
    }

    /**
     * The mass effects whose per-member effect also carries a number or a keyword.
     *
     * Written as its own shape rather than as a parameter on [groupStep] because the extra slot
     * changes both halves of the inversion: `member` has to be reconstructed from a value read back
     * out of the iterated effect, which [groupStep]'s fixed `member` never needs.
     */
    private fun <V> parameterizedGroupStep(
        template: String,
        name: String,
        parameter: Phrase<V>,
        plural: Boolean,
        member: (V, EffectTarget) -> Effect,
        read: (Effect) -> V?,
        canonicalForm: Boolean = true,
        other: Boolean = false,
    ): Phrase<CardScript> {
        fun scriptFor(value: V, filter: GameObjectFilter) = CardScript(
            spellEffect = Effects.ForEachInGroup(
                GroupFilter(filter, excludeSelf = other),
                member(value, EffectTarget.IterationEntity),
            ),
        )
        val rule = phrase<CardScript>(template, name = name) {
            // This shape carries durational and non-durational sentences alike — "{filter} get {v}
            // until end of turn" and "{self} deals {v} damage to each {filter}" — so the position
            // applies to the ones that have a duration to move.
            if (Durations.isDurational(template)) frontedDuration()
            if (template.contains("{self}")) slot("self", Primitives.self)
            slot("filter", if (plural) Filters.plural else Filters.filter)
            slot("v", parameter)
            build { scriptFor(it.value("v"), it.value("filter")) }
            match { script ->
                val filter = iteratedGroup(script.spellEffect) ?: return@match null
                val value = read(iteratedBody(script.spellEffect) ?: return@match null) ?: return@match null
                if (script != scriptFor(value, filter)) return@match null
                bind("self" to Unit, "filter" to filter, "v" to value)
            }
            canonical = canonicalForm
        }
        return if (canonicalForm) rule else alternate(rule)
    }

    /**
     * "Soldier creatures get +1/+1 and gain first strike until end of turn." — Gempalm Avenger.
     *
     * [pumpAndGrantTarget]'s group-side twin, and one rule for the same reason: the second clause
     * has no subject of its own.
     *
     * **One iteration carrying both effects, not two iterations over the same group.** The sentence
     * names its group once and says two things about *those* permanents, and the SDK spells that as
     * a `CompositeEffect` inside a single `ForEachInGroup` — which is what all eight hand-written
     * cards of this shape do (Overrun, Flame-Kin Zealot, Make a Stand, Dance of Shadows, Vampiric
     * Fury, Angel of the Dawn, Stagecoach Security, Preposterous Proportions). The rule used to
     * build two passes and assert that the doubled group "is the SDK's shape"; the differential
     * reported every one of the eight, which is what a claim like that looks like when it is wrong.
     * Two passes also gather twice, and nothing in the printed line says to.
     */
    private fun groupPumpAndGrant(
        prefix: String,
        name: String,
        canonicalForm: Boolean,
        other: Boolean = false,
    ): Phrase<CardScript> {
        fun scriptFor(
            modifiers: Pair<Int, Int>,
            keywords: List<Keyword>,
            filter: GameObjectFilter,
        ) = CardScript(
            spellEffect = Effects.ForEachInGroup(
                GroupFilter(filter, excludeSelf = other),
                Effects.Composite(
                    listOf(Effects.ModifyStats(modifiers.first, modifiers.second, EffectTarget.IterationEntity)) +
                        keywords.map { Effects.GrantKeyword(it, EffectTarget.IterationEntity) }
                ),
            )
        )
        val rule = phrase<CardScript>("$prefix{filter} get {mod} and gain {kws} until end of turn", name = name) {
            frontedDuration()
            slot("filter", Filters.plural)
            slot("mod", Primitives.statModifiers)
            slot("kws", Keywords.keywordRun)
            build { scriptFor(it.value("mod"), it.value("kws"), it.value("filter")) }
            match { script ->
                val filter = iteratedGroup(script.spellEffect) ?: return@match null
                val body = (iteratedBody(script.spellEffect) as? CompositeEffect)?.effects ?: return@match null
                val modifiers = fixedModifiers(body.firstOrNull()) ?: return@match null
                val keywords = grantedKeywords(body.drop(1)) ?: return@match null
                if (script != scriptFor(modifiers, keywords, filter)) return@match null
                bind("filter" to filter, "mod" to modifiers, "kws" to keywords)
            }
            canonical = canonicalForm
        }
        return if (canonicalForm) rule else alternate(rule)
    }

    /**
     * The same shape over a group that **excludes the source** — "tap all *other* creatures."
     *
     * `excludeSelf` is a field on the `GroupFilter` rather than on the base filter, which is exactly
     * why it is a separate rule and not a [Filters] layer: "other" is a fact about the iteration's
     * relationship to the ability's source, not about what a permanent is.
     */
    private fun otherGroupStep(
        template: String,
        name: String,
        member: (EffectTarget) -> Effect,
    ): Phrase<CardScript> {
        fun scriptFor(filter: GameObjectFilter) = CardScript(
            spellEffect = Effects.ForEachInGroup(
                GroupFilter(filter, excludeSelf = true),
                member(EffectTarget.IterationEntity),
            ),
        )
        return phrase(template, name = name) {
            slot("filter", Filters.plural)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val filter = iteratedGroup(script.spellEffect) ?: return@match null
                if (script != scriptFor(filter)) return@match null
                bind("filter" to filter)
            }
        }
    }

    /**
     * "Destroy all creatures. They can't be regenerated." — Wrath of God.
     *
     * Two printed sentences and one model: `noRegenerate` is a field on the *same* iteration, not a
     * second effect, so [sequence] has nothing to split. The rule therefore spans both sentences,
     * which is what makes the plain "Destroy all creatures." rule above safe — a sweep that forbids
     * regeneration refuses to print as one that does not.
     */
    /**
     * "Destroy all creatures." — the sweep, through [Effects.DestroyAll] rather than an iteration.
     *
     * Not `ForEachInGroup(filter, Destroy(IterationEntity))`, which is the same sentence's other SDK spelling
     * and the one this rule used to build. `DestroyAll` lowers to the gather-then-move pipeline, and
     * the difference is not cosmetic: the gather reads the battlefield through *projected* state, so
     * a filter that names a characteristic a continuous effect can change ("nonland permanents with
     * mana value 1 or less" — Pest Control) is evaluated against what the permanents actually are.
     * That is this repo's standing rule for battlefield filters, and it is why the facade exists.
     */
    private val destroyAll: Phrase<CardScript> = run {
        fun scriptFor(filter: GameObjectFilter) = CardScript(spellEffect = Effects.DestroyAll(filter))
        phrase("destroy all {filter}", name = "destroy all") {
            slot("filter", Filters.plural)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val filter = destroyedGroup(script.spellEffect) ?: return@match null
                if (script != scriptFor(filter)) return@match null
                bind("filter" to filter)
            }
        }
    }

    private val destroyAllNoRegenerate: Phrase<CardScript> = run {
        fun scriptFor(filter: GameObjectFilter) = CardScript(
            spellEffect = Effects.DestroyAll(filter, noRegenerate = true),
        )
        phrase("destroy all {filter}. they can't be regenerated", name = "destroy all without regeneration") {
            slot("filter", Filters.plural)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val filter = destroyedGroup(script.spellEffect) ?: return@match null
                if (script != scriptFor(filter)) return@match null
                bind("filter" to filter)
            }
        }
    }

    /**
     * "Return each other creature you control to its owner's hand." — Denizen of the Deep.
     *
     * Its own rule rather than an [otherGroupStep] row, because the SDK spelling differs where it
     * matters. [otherGroupStep] builds `ForEachInGroup`, which iterates and applies; a bounce sweep
     * is the **gather-then-move pipeline** `Patterns.Group.returnAllToHand` lowers to, and the
     * difference is the one [destroyAll]'s KDoc records: the gather reads the battlefield through
     * *projected* state, so a filter naming a characteristic a continuous effect can change is
     * evaluated against what the permanents actually are. Every hand-written mass bounce in the
     * corpus uses the pipeline, so this is also the spelling the differential can compare.
     *
     * "Each other" plus a singular noun rather than "all other" plus a plural: which one a card
     * prints is a fact about the sentence's shape, not about the group, so the noun is
     * [Filters.filter] — the article-less singular — exactly as [groupStep]'s `plural = false` rows
     * take it.
     *
     * The untargeted **"return all {filter} to their owners' hands"** sweep — 32 corpus cards, and
     * the natural companion — is deliberately not here: those cards are hand-written against the
     * raw gather/move pair rather than the facade, so the row needs the differential run that
     * settles which spelling is canonical. It is this band's named next row.
     */
    private val returnOtherGroupToHand: Phrase<CardScript> = run {
        fun scriptFor(filter: GameObjectFilter) = CardScript(
            spellEffect = Patterns.Group.returnAllToHand(GroupFilter(filter, excludeSelf = true)),
        )
        phrase("return each other {filter} to its owner's hand", name = "return each other to hand") {
            slot("filter", Filters.filter)
            build { scriptFor(it.value("filter")) }
            match { script ->
                // Both sweeps lower to the same gather-then-move pair, so the destructuring is
                // [destroyedGroup]'s; the reconstruct-and-compare below is what tells them apart.
                val filter = destroyedGroup(script.spellEffect) ?: return@match null
                if (script != scriptFor(filter)) return@match null
                bind("filter" to filter)
            }
        }
    }

    /**
     * "When this land enters, return a land you control to its owner's hand." — the ten Karoo
     * bounce lands, Zell Dincht, Shrieking Drake, Emancipation Angel.
     *
     * The **untargeted** sibling of the "return target {filter} to its owner's hand" row, and the
     * article is the whole difference, as it is for [Graveyard]'s "exile a card from a graveyard":
     * only the word "target" makes a target (CR 115.10a), so the permanent is chosen as the ability
     * resolves, a shroud or hexproof permanent of your own is a legal choice, and there is nothing
     * to become illegal and fizzle the ability. It declares no `TargetRequirement` and collects the
     * candidates itself — gather your permanents of the kind, choose exactly one, move it — which is
     * the pipeline Shrieking Drake was already hand-written as.
     *
     * "You control" is the gather's `player`, not a controller predicate on the filter. Both mean
     * the same thing to `BattlefieldMatching`, and the player is the spelling the hand-written cards
     * use for a pipeline that gathers one player's permanents. `useTargetingUI` is set because the
     * candidates are permanents on the battlefield, and picking them there is how every other
     * battlefield choice in the client looks.
     *
     * Singular and uncounted. "Return two lands you control" is a different sentence, and the cost
     * form — "{2}, Return a land you control to its owner's hand:" — is [Costs]' `returnToHand`.
     */
    private val returnOneYouControlToHand: Phrase<CardScript> = run {
        fun scriptFor(filter: GameObjectFilter) = CardScript(
            spellEffect = CompositeEffect(
                listOf(
                    GatherCardsEffect(
                        source = CardSource.BattlefieldMatching(filter = filter, player = Player.You),
                        storeAs = YOUR_PERMANENTS,
                    ),
                    SelectFromCollectionEffect(
                        from = YOUR_PERMANENTS,
                        selection = SelectionMode.ChooseExactly(DynamicAmount.Fixed(1)),
                        storeSelected = RETURNED,
                        prompt = "Return a permanent you control to its owner's hand",
                        useTargetingUI = true,
                    ),
                    MoveCollectionEffect(
                        from = RETURNED,
                        destination = CardDestination.ToZone(Zone.HAND),
                    ),
                )
            )
        )
        phrase(
            "return {filter} you control to its owner's hand",
            name = "return a chosen permanent you control to hand",
        ) {
            slot("filter", Filters.indefinite)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val steps = (script.spellEffect as? CompositeEffect)?.effects ?: return@match null
                val gather = steps.firstOrNull() as? GatherCardsEffect ?: return@match null
                val source = gather.source as? CardSource.BattlefieldMatching ?: return@match null
                if (script != scriptFor(source.filter)) return@match null
                bind("filter" to source.filter)
            }
        }
    }

    /**
     * [returnOneYouControlToHand]'s two collection names: wiring no printed word determines. The
     * differential renames generated pipeline keys, so the hand-written `gathered0`/`selected1`
     * compare equal to these.
     */
    private const val YOUR_PERMANENTS = "your_permanents"
    private const val RETURNED = "returned"

    /**
     * "Put a +1/+1 counter on each creature you control." — Abzan Ascendancy, Cathars' Crusade,
     * Leader's Talent.
     *
     * [putCountersOnTargetPermanent]'s group twin: the same two quantities (the article for one, a
     * number word from two up) over "each" and a singular noun, which is how Oracle templates every
     * mass counter placement. The SDK spells it as [groupStep] spells a sweep — one `ForEachInGroup`
     * over a bare `GroupFilter` whose body adds the counters to [EffectTarget.IterationEntity].
     */
    private val groupCounters: List<Phrase<CardScript>> = run {
        fun scriptFor(kind: CounterType, count: Int, filter: GameObjectFilter) = CardScript(
            spellEffect = Effects.ForEachInGroup(
                GroupFilter(filter),
                Effects.AddCounters(kind, count, EffectTarget.IterationEntity),
            ),
        )
        fun rule(template: String, name: String, quantity: Phrase<*>?) = phrase<CardScript>(template, name = name) {
            slot("kind", if (quantity == null) Primitives.singularCounterKind else Primitives.counterKind)
            if (quantity != null) slot("n", quantity)
            slot("filter", Filters.filter)
            build { scriptFor(it.value("kind"), if (quantity == null) 1 else it.int("n"), it.value("filter")) }
            match { script ->
                val filter = iteratedGroup(script.spellEffect) ?: return@match null
                val (kind, count) =
                    countersAdded(iteratedBody(script.spellEffect), EffectTarget.IterationEntity) ?: return@match null
                if (quantity == null && count != 1) return@match null
                if (quantity != null && !(count >= 2 && Cardinals.spellable(count))) return@match null
                if (script != scriptFor(kind, count, filter)) return@match null
                bind("kind" to kind, "n" to count, "filter" to filter)
            }
        }
        listOf(
            rule("put {kind} counter on each {filter}", "put a counter on each", null),
            rule("put {n} {kind} counters on each {filter}", "put counters on each", Cardinals.word),
        )
    }

    private val groupSteps: List<Phrase<CardScript>> = listOf(
        destroyAll,
        groupStep("exile all {filter}", "exile all", plural = true) { Effects.Exile(it) },
        groupStep("tap all {filter}", "tap all", plural = true) { Effects.Tap(it) },
        groupStep("untap all {filter}", "untap all", plural = true) { Effects.Untap(it) },
        // "Creatures you control can't be blocked this turn." — Jace, Arcane Strategist's ultimate,
        // and the group row of [Combat]'s durational evasion family. It lives here rather than there
        // because a mass grant is one `ForEachInGroup`, which is this shape and not the quantified
        // target one.
        groupStep("{filter} can't be blocked this turn", "a group can't be blocked", plural = true) {
            Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, it)
        },
        otherGroupStep("tap all other {filter}", "tap all other") { Effects.Tap(it) },
        otherGroupStep("untap all other {filter}", "untap all other") { Effects.Untap(it) },
        returnOtherGroupToHand,
        returnOneYouControlToHand,
        destroyAllNoRegenerate,
        parameterizedGroupStep(
            "{filter} get {v} until end of turn", "a group gets",
            parameter = Primitives.statModifiers, plural = true,
            member = { (power, toughness), target -> Effects.ModifyStats(power, toughness, target) },
            read = ::fixedModifiers,
        ),
        parameterizedGroupStep(
            "{filter} gain {v} until end of turn", "a group gains a keyword",
            parameter = Keywords.keyword, plural = true,
            member = { keyword, target -> Effects.GrantKeyword(keyword, target) },
            read = ::grantedKeyword,
        ),
        parameterizedGroupStep(
            "{self} deals {v} damage to each {filter}", "deals damage to each",
            parameter = Primitives.cardinal, plural = false,
            member = { amount, target -> Effects.DealDamage(amount, target) },
            read = ::damageDealt,
        ),
        // "All creatures get -5/-5 until end of turn." — the same value with the word "all" in
        // front, which `GroupFilter` has no room for. The bare form is canonical because it is what
        // the modern lord and mass-pump templating prints; this parses and never prints, so those
        // cards come back as a variant. Same treatment [Statics.lordStatic] gives the static side.
        parameterizedGroupStep(
            "all {filter} get {v} until end of turn", "all of a group gets",
            parameter = Primitives.statModifiers, plural = true,
            member = { (power, toughness), target -> Effects.ModifyStats(power, toughness, target) },
            read = ::fixedModifiers,
            canonicalForm = false,
        ),
        parameterizedGroupStep(
            "all {filter} gain {v} until end of turn", "all of a group gains a keyword",
            parameter = Keywords.keyword, plural = true,
            member = { keyword, target -> Effects.GrantKeyword(keyword, target) },
            read = ::grantedKeyword,
            canonicalForm = false,
        ),
        groupPumpAndGrant("", "a group gets and gains", canonicalForm = true),
        groupPumpAndGrant("all ", "all of a group gets and gains", canonicalForm = false),
        // "When ~ enters, other creatures you control get +0/+1 until end of turn." — Drogskol
        // Shieldmate, Syr Alin, Loxodon Sergeant. The same three pumps over a group that leaves the
        // source out. "Other" is `GroupFilter.excludeSelf` — a fact about the iteration's relation to
        // the source, not about what a member is — so it is a flag on the shape, as on
        // [otherGroupStep], rather than a [Filters] layer.
        parameterizedGroupStep(
            "other {filter} get {v} until end of turn", "other members of a group get",
            parameter = Primitives.statModifiers, plural = true,
            member = { (power, toughness), target -> Effects.ModifyStats(power, toughness, target) },
            read = ::fixedModifiers,
            other = true,
        ),
        parameterizedGroupStep(
            "other {filter} gain {v} until end of turn", "other members of a group gain a keyword",
            parameter = Keywords.keyword, plural = true,
            member = { keyword, target -> Effects.GrantKeyword(keyword, target) },
            read = ::grantedKeyword,
            other = true,
        ),
        groupPumpAndGrant("other ", "other members of a group get and gain", canonicalForm = true, other = true),
    ) + groupCounters

    // ---------------------------------------------------------------------------------------
    // Damage whose amount is not a numeral
    // ---------------------------------------------------------------------------------------

    /**
     * "~ deals X damage to any target." — the X spells.
     *
     * `DynamicAmount.XValue` is a *constant* in the model and a literal in the text, so these go
     * through [amountStep] rather than [countedStep]: there is no number to read back, only a
     * reconstruction to compare against.
     */
    private val xDamageSteps: List<Phrase<CardScript>> = listOf(
        amountStep("{self} deals X damage to any target", "deals X damage to any target", DynamicAmount.XValue) {
            CardScript(
                spellEffect = Effects.DealDamage(it, Targets.bound()),
                targetRequirements = listOf(Targets.any()),
            )
        },
        amountStep(
            "{self} deals X damage to target player or planeswalker",
            "deals X damage to target player or planeswalker",
            DynamicAmount.XValue,
        ) {
            CardScript(
                spellEffect = Effects.DealDamage(it, Targets.bound()),
                targetRequirements = listOf(Targets.playerOrPlaneswalker()),
            )
        },
        amountStep(
            "{self} deals damage to target opponent or planeswalker equal to the sacrificed creature's power",
            "deals damage equal to the sacrificed creature's power",
            DynamicAmounts.sacrificedPower(),
        ) {
            CardScript(
                spellEffect = Effects.DealDamage(it, Targets.bound()),
                targetRequirements = listOf(Targets.opponentOrPlaneswalker()),
            )
        },
    )

    /**
     * "~ deals 1 damage to each creature and each player." — the symmetric sweeps.
     *
     * One printed sentence, two effects: the board half is the ordinary [groupStep] iteration and
     * the player half is a single damage effect aimed at `Player.Each`. It is one rule rather than a
     * [sequence] because the sentence is one sentence; a card printing the two halves separately
     * denotes the identical model and comes back as a variant.
     *
     * **The player half has two SDK spellings and this emits one.** `DealDamage(n, PlayerRef(Each))`
     * and `ForEachPlayer(Each, [DealDamage(n, Controller)])` are equivalent for a fixed amount, and
     * the second is what the grammar prints — not because per-player controller rebinding is needed
     * here, but because it is the spelling the corpus actually uses: 21 hand-written cards of this
     * shape write it and none writes the other, so printing the other would be the grammar inventing
     * a house style. The differential reported ten of the 21 the moment it could read them, which is
     * the whole argument: a rule may pick either of two spellings, but not the one nobody writes.
     */
    private fun damageToEachAndEachPlayer(
        template: String,
        name: String,
        amount: Phrase<Int>?,
        fixed: DynamicAmount?,
    ): Phrase<CardScript> {
        fun scriptFor(value: DynamicAmount, filter: GameObjectFilter) = CardScript(
            spellEffect = Effects.ForEachInGroup(GroupFilter(filter), Effects.DealDamage(value, EffectTarget.IterationEntity)) then
                Effects.ForEachPlayer(
                    Player.Each,
                    listOf(Effects.DealDamage(value, EffectTarget.Controller)),
                )
        )
        return phrase(template, name = name) {
            slot("self", Primitives.self)
            slot("filter", Filters.filter)
            if (amount != null) slot("n", amount)
            build { bindings ->
                val value = fixed ?: DynamicAmount.Fixed(bindings.int("n"))
                scriptFor(value, bindings.value("filter"))
            }
            match { script ->
                val effects = (script.spellEffect as? CompositeEffect)?.effects ?: return@match null
                val filter = iteratedGroup(effects.firstOrNull()) ?: return@match null
                val perPlayer = iteratedPlayers(effects.getOrNull(1)) ?: return@match null
                val value = (perPlayer as? DealDamageEffect)?.amount ?: return@match null
                if (fixed != null && value != fixed) return@match null
                val number = if (fixed != null) null else value.fixed() ?: return@match null
                if (script != scriptFor(value, filter)) return@match null
                bind("self" to Unit, "filter" to filter, "n" to number)
            }
        }
    }

    // ---------------------------------------------------------------------------------------
    // Counting the battlefield — "You gain 2 life for each Mountain target opponent controls."
    // ---------------------------------------------------------------------------------------

    /** "Draw a card for each tapped creature target opponent controls." — Theft of Dreams. */
    private val drawForEach: Phrase<CardScript> = run {
        fun scriptFor(counted: GameObjectFilter) = CardScript(
            spellEffect = Effects.DrawCards(DynamicAmount.AggregateBattlefield(Player.TargetOpponent, counted)),
            targetRequirements = listOf(Targets.opponent()),
        )
        phrase("draw a card for each {filter} target opponent controls", name = "draw for each") {
            slot("filter", Filters.filter)
            build { scriptFor(it.value("filter")) }
            match { script ->
                val amount = (script.spellEffect as? DrawCardsEffect)?.count
                    as? DynamicAmount.AggregateBattlefield ?: return@match null
                if (script != scriptFor(amount.filter)) return@match null
                bind("filter" to amount.filter)
            }
        }
    }

    /**
     * "Draw a card for each card you've discarded this turn." — Change of Fortune, Green Goblin,
     * Misty Knight; "…for each creature that died this turn." — Deadly Embrace.
     *
     * [drawForEach]'s sentence over a **turn tally** instead of a battlefield filter, and the two
     * cannot be one rule: that one counts a set of objects a [Filters] noun phrase names and this
     * one counts something the game tallied over the turn, which has no filter, no zone and no
     * controller clause for that vocabulary to spell. [Amounts.turnTally] is the noun, so every row
     * added there reaches this verb without being told.
     */
    private val drawForEachTally: Phrase<CardScript> = run {
        fun scriptFor(amount: DynamicAmount) = CardScript(spellEffect = Effects.DrawCards(amount))
        phrase("draw a card for each {tally}", name = "draw for each turn tally") {
            slot("tally", Amounts.turnTally)
            build { scriptFor(it.value("tally")) }
            match { script ->
                val amount = (script.spellEffect as? DrawCardsEffect)?.count ?: return@match null
                if (script != scriptFor(amount)) return@match null
                bind("tally" to amount)
            }
        }
    }

    /**
     * "You gain N life for each …" — the first rules whose amount is a [DynamicAmount] rather than
     * a numeral.
     *
     * Two shapes over disjoint counts, for exactly the reason the draw rules are two: the SDK writes
     * "1 life for each X" as the bare count and "2 life for each X" as `Multiply(count, 2)`, so one
     * is not a special case of the other in the model either. Refusing 1 in the multiplying rule is
     * what keeps one printed form per model.
     *
     * The *whose battlefield* half is a `Player` inside the aggregate and, when it is a targeted
     * one, a `TargetRequirement` beside it — two places for one printed clause, which is why the
     * surface and both halves are passed together rather than derived.
     */
    private fun gainLifeForEach(
        surface: String,
        player: Player,
        requirements: List<TargetRequirement>,
        narrowing: (GameObjectFilter) -> GameObjectFilter? = { it },
    ): List<Phrase<CardScript>> {
        fun scriptFor(amount: DynamicAmount) = CardScript(
            spellEffect = Effects.GainLife(amount),
            targetRequirements = requirements,
        )

        fun count(filter: GameObjectFilter): DynamicAmount = DynamicAmount.AggregateBattlefield(player, filter)

        /** The aggregate this surface spells, or null when the value counts someone else's board. */
        fun aggregate(amount: DynamicAmount?): DynamicAmount.AggregateBattlefield? =
            (amount as? DynamicAmount.AggregateBattlefield)
                ?.takeIf { it == count(it.filter) }

        val one = phrase("you gain 1 life for each {filter}$surface", name = "gain one life for each") {
            slot("filter", Filters.filter)
            build { scriptFor(count(narrowing(it.value("filter")) ?: return@build null)) }
            match { script ->
                val total = aggregate((script.spellEffect as? GainLifeEffect)?.amount) ?: return@match null
                if (script != scriptFor(total)) return@match null
                bind("filter" to (narrowing(total.filter) ?: return@match null))
            }
        }
        val many = phrase("you gain {n} life for each {filter}$surface", name = "gain life for each") {
            slot("n", Primitives.cardinal)
            slot("filter", Filters.filter)
            build { bindings ->
                val multiplier = bindings.int("n")
                if (multiplier < 2) return@build null
                val filter = narrowing(bindings.value("filter")) ?: return@build null
                scriptFor(DynamicAmount.Multiply(count(filter), multiplier))
            }
            match { script ->
                val product = (script.spellEffect as? GainLifeEffect)?.amount as? DynamicAmount.Multiply
                    ?: return@match null
                val total = aggregate(product.amount) ?: return@match null
                if (product.multiplier < 2) return@match null
                if (script != scriptFor(product)) return@match null
                bind("n" to product.multiplier, "filter" to (narrowing(total.filter) ?: return@match null))
            }
        }
        return listOf(one, many)
    }

    /**
     * The same pair over every row of [Amounts.scopes] — "you gain 1 life for each creature you
     * control." (Conclave Phalanx) and "for each attacking creature." (Respite) alongside the
     * battlefield spelling the rule was born with.
     *
     * The targeted row below is *not* a member of the layer, and that is the layer's own boundary:
     * "target opponent controls" puts a `TargetRequirement` beside the aggregate's `Player`, so the
     * clause changes the script in a second place and is a row this family owns rather than one it
     * borrows.
     */
    private val gainLifeForEachScope: List<Phrase<CardScript>> =
        Amounts.perScope { scope ->
            oneOf(
                "gain life for each of ${scope.where}",
                gainLifeForEach(scope.surface, scope.player, emptyList(), scope::narrowing),
            )
        }

    // ---------------------------------------------------------------------------------------
    // The sentence, the sequence, and the line
    // ---------------------------------------------------------------------------------------

    /**
     * Every clause rule, as one alternation.
     *
     * [Mana.addClause] is a member declared elsewhere: producing mana is a spell effect in its own
     * right (Dark Ritual) *and* the effect clause of nearly every activated ability, so its two
     * halves — the sentence and the choice form that denotes several abilities — are kept together
     * in [Mana] rather than split across two files by which slot each one reaches. [Library],
     * [Hand], [SelfSteps] and [Combat] are the same: one file per topic, all of them rows here.
     */
    /**
     * "You gain 3 life for each creature attacking you." — Blessed Reversal.
     *
     * Not a surface of [gainLifeForEach], because "attacking you" is *two* fields in the model — the
     * opponents' battlefield and the attacking state — for one printed phrase, and a rule that
     * slotted the noun would have to put half of the phrase in the slot and half in the surface.
     * Spelled once, with the noun fixed.
     */
    private val gainLifePerAttacker: Phrase<CardScript> = run {
        fun scriptFor(multiplier: Int) = CardScript(
            spellEffect = Effects.GainLife(
                DynamicAmount.Multiply(
                    DynamicAmount.AggregateBattlefield(
                        Player.EachOpponent,
                        GameObjectFilter.Creature.attacking(),
                    ),
                    multiplier,
                )
            )
        )
        phrase("you gain {n} life for each creature attacking you", name = "gain life per attacker") {
            slot("n", Primitives.cardinal)
            build { bindings -> bindings.int("n").takeIf { it >= 2 }?.let(::scriptFor) }
            match { script ->
                val product = (script.spellEffect as? GainLifeEffect)?.amount as? DynamicAmount.Multiply
                    ?: return@match null
                if (product.multiplier < 2 || script != scriptFor(product.multiplier)) return@match null
                bind("n" to product.multiplier)
            }
        }
    }

    /**
     * Every atom that does **not** turn on the pronoun — what both cascades share.
     *
     * The anaphor vocabulary is the one thing a [Cascade] supplies for itself, because it is the one
     * thing whose meaning depends on where the clause sits. Everything here means the same in every
     * position, so it is built once.
     */
    // ---------------------------------------------------------------------------------------
    // The same seven sentences over a **characteristic of an object** — one shape, three positions
    // ---------------------------------------------------------------------------------------

    /**
     * "You gain life equal to **its** toughness.", "Each opponent loses life equal to **that card's**
     * mana value." — [lifeChanges]' rows over [Amounts.propertyOf] instead of [Amounts.count].
     *
     * A shape instantiated per anaphor position rather than a row of the shared vocabulary, and the
     * corpus is what forces it: one printed word names a different object in every sentence it
     * stands in. Syr Ginger's "its" is the source it sacrificed, Divine Offering's is the artifact
     * the clause before it destroyed, Grim Feast's is the creature its filtered trigger matched.
     * Nothing in the words says which — the position says it — so this is [SelfSteps.retargetable]'s
     * treatment one layer down: the *amount* moves with the position while the seven sentences,
     * their scripts and their fail-closed reconstructions stay one piece of code.
     *
     * The three instantiations are the three the rest of the file already draws, and they are
     * offered exactly where their nominative twins are, which is what keeps one reading per text:
     * [sourceLifeByProperty] beside [SelfSteps.anaphoric] in a first clause, [targetLifeByProperty]
     * beside [Continuations] in a later one, [triggeringLifeByProperty] beside
     * [SelfSteps.triggering] inside a filtered trigger. Registering any of them in two positions
     * would be two models for one text — the bug the differential caught on "Untap target creature.
     * It gets +2/+4", in a sentence where it would be just as invisible.
     *
     * There is no numeral twin and no leading form. "You gain its power life" is not English, and
     * the value has no numeral spelling at all, so this is one clause per row rather than a
     * [countedStepPair].
     */
    private fun lifeByProperty(
        possessive: Phrase<Unit>,
        reference: EffectTarget.SingleEntity,
        tag: String,
    ): List<Phrase<CardScript>> {
        val characteristic = Amounts.propertyOf(possessive, reference, tag)
        return lifeChanges.map { row ->
            phrase<CardScript>(row.equalTo, name = "${row.name} by ${tag}'s characteristic") {
                slot("amount", characteristic)
                build { row.script(it.value("amount")) }
                match { model ->
                    val value = row.amount(model.spellEffect ?: return@match null) ?: return@match null
                    if (model != row.script(value)) return@match null
                    if (value !is DynamicAmount.EntityProperty || value.entity != reference) return@match null
                    bind("amount" to value)
                }
            }
        }
    }

    /** "…equal to **~'s** power." — the source, which every position but a filtered trigger reads. */
    private val sourceLifeByProperty: List<Phrase<CardScript>> =
        lifeByProperty(Primitives.selfPossessive, EffectTarget.Self, "the source")

    /**
     * "…equal to **its** mana value." after a clause has chosen something — what [Continuations]'
     * position reads.
     *
     * Offered in a later clause only, where the pronoun is the target's, so the same words never
     * carry both this reading and [sourceLifeByProperty]'s.
     */
    private val targetLifeByProperty: List<Phrase<CardScript>> =
        lifeByProperty(Primitives.targetPossessive, EffectTarget.ContextTarget(0), "the chosen object")

    /**
     * "Destroy target creature. **Its controller loses 2 life.**" — Bitter Downfall, Despoil,
     * Death Bomb, Clutch of the Undercity; "…loses life equal to …" by the same pair.
     *
     * [lifeChanges]' loss row with the third-person recipient the SDK spells
     * `EffectTarget.TargetController`, the field [Tokens]' "its controller creates" rows set. Like
     * those it is offered only where [targetLifeByProperty] is — a later clause, after the sentence
     * that chose the permanent — and `renumbered` refuses it unless the line declared exactly one
     * permanent target, so "Counter target spell. Its controller loses 3 life." (the spell's
     * controller, no permanent to name) and a line with two targets decline rather than guess.
     */
    private val targetControllerLosesLife: List<Phrase<CardScript>> = countedStepPair(
        "its controller loses {n} life", "its controller loses life equal to {amount}",
        "its controller loses life",
        script = { CardScript(spellEffect = Effects.LoseLife(it, EffectTarget.TargetController)) },
        amount = ::lifeLostAmount,
    )

    /**
     * The filtered-trigger reading: the name still means the source, the pronoun means the object
     * the trigger matched. Both are offered, with disjoint surfaces, exactly as
     * [SelfSteps.triggering] offers its two.
     */
    private val triggeringLifeByProperty: List<Phrase<CardScript>> =
        lifeByProperty(Primitives.selfNamedPossessive, EffectTarget.Self, "the named source") +
            lifeByProperty(Primitives.itsPronoun, EffectTarget.TriggeringEntity, "the triggering permanent")

    // ---------------------------------------------------------------------------------------
    // Damage equal to a characteristic of the object dealing it — the same three positions
    // ---------------------------------------------------------------------------------------

    /**
     * "~ deals damage equal to **its** power to any target." — Spikeshot Goblin, Ghitu Fire-Eater,
     * Heartfire Hero, Warstorm Surge: the object that deals the damage is the object whose
     * characteristic sizes it.
     *
     * [lifeByProperty]'s treatment for the damage verb, and for its reason: "its" names a different
     * object in each position, so the amount is instantiated per position rather than added to
     * [Amounts.count]. The damage verb adds one more thing that moves with the position — **who
     * deals the damage**. In a first clause the subject is the source, which is what
     * `DealDamageEffect` assumes with no `damageSource`; in a filtered trigger "it" is the creature
     * the trigger matched, so Warstorm Surge's model names it as `damageSource` as well as the
     * amount's object. The subject and the possessive are one anaphor, so they are slotted together
     * and the reconstruction refuses a model whose amount and dealer disagree.
     *
     * **"Its", not "~'s", prints.** Unlike the life sentences, the subject has already named the
     * object, so Oracle uses the pronoun after it: "~ deals damage equal to its power" on every card
     * this reads, and never "~'s power". The name parses as an alternate.
     *
     * The bite — "Target creature you control deals damage equal to its power to …", and its later
     * clause "It deals damage equal to its power to target creature you don't control" — is *not*
     * here: its dealer is the target, and its recipient is a second target a continuation would have
     * to introduce. That is a sentence family of its own.
     */
    private fun damageByProperty(
        subject: Phrase<Unit>,
        possessive: Phrase<Unit>,
        reference: EffectTarget.SingleEntity,
        damageSource: EffectTarget?,
        tag: String,
    ): List<Phrase<CardScript>> {
        val characteristic = Amounts.propertyOf(possessive, reference, tag)

        /** The amount [model] deals, when it is a characteristic of [reference]. */
        fun propertyDealt(model: CardScript): DynamicAmount? {
            val value = damageDealtAmount(model.spellEffect ?: return null) ?: return null
            return value.takeIf { it is DynamicAmount.EntityProperty && it.entity == reference }
        }

        val named = damageRecipients.map { row ->
            phrase<CardScript>(
                "{subject} deals damage equal to {amount} to ${row.words}",
                name = "${row.name} by $tag's characteristic",
            ) {
                slot("subject", subject)
                slot("amount", characteristic)
                build { row.script(it.value("amount"), damageSource) }
                match { model ->
                    val value = propertyDealt(model) ?: return@match null
                    if (model != row.script(value, damageSource)) return@match null
                    bind("subject" to Unit, "amount" to value)
                }
            }
        }

        // "…to target creature with flying", "…to up to one target creature" (Legolas) — the
        // filtered recipient, over the two singular quantifier rows [damageToTargetPermanent] takes.
        val filtered = Targets.singularQuantifiers.map { quantifier ->
            fun scriptFor(amount: DynamicAmount, filter: GameObjectFilter) = CardScript(
                spellEffect = Effects.DealDamage(amount, Targets.bound(), damageSource),
                targetRequirements = listOf(quantifier.requirement(1, filter)),
            )
            phrase<CardScript>(
                quantifier.splice("{subject} deals damage equal to {amount} to {q}target {filter}"),
                name = "deals damage to target permanent, ${quantifier.name}, by $tag's characteristic",
            ) {
                slot("subject", subject)
                slot("amount", characteristic)
                slot("filter", Filters.filter)
                build { scriptFor(it.value("amount"), it.value("filter")) }
                match { model ->
                    val value = propertyDealt(model) ?: return@match null
                    val requirement = model.targetRequirements.singleOrNull() ?: return@match null
                    val filter = Targets.targetedFilter(requirement) ?: return@match null
                    if (model != scriptFor(value, filter)) return@match null
                    bind("subject" to Unit, "amount" to value, "filter" to filter)
                }
            }
        }
        return named + filtered
    }

    /** The possessive a damage sentence takes after naming the source as its subject: "its" prints. */
    private val dealerPossessive: Phrase<Unit> = oneOf(
        "the source's, after its subject",
        constant("its", Unit),
        alternate(constant("${Normalizer.SELF}'s", Unit)),
    )

    /** "~ deals damage equal to its power to any target." — the source deals it, sized by itself. */
    private val sourceDamageByProperty: List<Phrase<CardScript>> =
        damageByProperty(Primitives.self, dealerPossessive, EffectTarget.Self, damageSource = null, "the source")

    /**
     * "Whenever a creature you control enters, **it** deals damage equal to **its** power to any
     * target." — the filtered-trigger reading, where both the dealer and the amount are the object
     * the trigger matched. Only the pronoun half: the name-subject sentences there are the source's,
     * and "~ deals damage equal to its power" inside a filtered trigger would leave "its" between the
     * two readings.
     */
    private val triggeringDamageByProperty: List<Phrase<CardScript>> =
        damageByProperty(
            Primitives.itPronoun,
            Primitives.itsPronoun,
            EffectTarget.TriggeringEntity,
            damageSource = EffectTarget.TriggeringEntity,
            "the triggering permanent",
        )

    private val nonAnaphoric: List<Phrase<CardScript>> =
        listOf(
            drawOne,
            drawMany,
            targetPlayerDrawsOne,
            targetPlayerDrawsMany,
            targetOpponentDrawsOne,
            targetOpponentDrawsMany,
        ) +
            countedSteps +
            xDamageSteps +
            damageToTargetPermanent +
            damageToEachAndEachPlayer(
                "{self} deals {n} damage to each {filter} and each player",
                "deals damage to each permanent and each player",
                amount = Primitives.cardinal,
                fixed = null,
            ) +
            damageToEachAndEachPlayer(
                "{self} deals X damage to each {filter} and each player",
                "deals X damage to each permanent and each player",
                amount = null,
                fixed = DynamicAmount.XValue,
            ) +
            pumpTargetPermanent +
            mayPumpTargetPermanent +
            animateTargetPermanent +
            grantToTargetPermanent +
            protectionFromChosenColorToTarget +
            pumpAndGrantTarget +
            putCountersOnTargetPermanent +
            permanentSteps +
            groupSteps +
            drawForEach +
            drawForEachTally +
            gainLifePerAttacker +
            gainLifeForEachScope +
            gainLifeForEach(" target opponent controls", Player.TargetOpponent, listOf(Targets.opponent())) +
            turnSteps +
            sentenceClauses +
            exchangeControl +
            fightTargets +
            Stack.clauses +
            Mana.addClause +
            Mana.addClauses +
            Mana.restricted +
            Library.clauses +
            TopOfLibrary.clauses +
            Hand.clauses +
            Combat.clauses +
            Graveyard.clauses +
            Amounts.clauses +
            Morph.clauses +
            CreatureTypes.clauses +
            Tokens.clauses +
            Prevention.clauses +
            Recursion.clauses +
            SelfSteps.clauses

    /**
     * One clause, plus the joined form of two.
     *
     * "~ deals 4 damage to any target and you gain 4 life." and "~ deals 4 damage to any target. You
     * gain 4 life." denote the identical `CompositeEffect`: the model has no room for the
     * conjunction, so exactly one of the two is canonical and the other parses without printing.
     * The sequence wins because it is what the corpus overwhelmingly prints and because it composes
     * to any length; a card printing the join comes back as a
     * [com.wingedsheep.assay.gate.LineVerdict.VARIANT], which says the reading was right and only
     * the spelling moved.
     */

    /**
     * What joins one clause to the next inside a line — a full stop, "and", or ", then".
     *
     * All three denote the same thing, because a `CompositeEffect` has no room for the conjunction:
     * the model says *these effects, in this order* and nothing about the word between them. So the
     * full stop is canonical and the other two are [alternate]s, and a card printing a join comes
     * back as a [com.wingedsheep.assay.gate.LineVerdict.VARIANT] — the reading was right, only the
     * spelling moved, which is worth strictly more than the decline it replaces.
     *
     * The separator belongs to the *tail* rather than to the run, which is what lets one line mix
     * them: "Scry 2, then draw two cards. You lose 2 life." is three clauses joined two different
     * ways, and it folds to the same flat composite the all-full-stops spelling does. A run with one
     * separator could not read that line at all, and a join rule that was itself a clause would have
     * folded it into a *nested* composite — a model no card carries and nothing could print.
     */
    private fun tail(
        separator: String,
        canonicalJoin: Boolean,
        later: Phrase<CardScript>,
        name: String,
    ): Phrase<CardScript> {
        val rule = phrase<CardScript>("$separator{clause}", name = name) {
            slot("clause", later)
            build { it.value("clause") }
            match { bind("clause" to it) }
            canonical = canonicalJoin
        }
        return if (canonicalJoin) rule else alternate(rule)
    }

    private fun tailsOf(later: Phrase<CardScript>, name: String): Phrase<CardScript> = oneOf(
        name,
        tail(". ", canonicalJoin = true, later = later, name = name),
        tail(", then ", canonicalJoin = false, later = later, name = name),
        tail(" and ", canonicalJoin = false, later = later, name = name),
    )

    /**
     * "Target creature gets +1/+3 until end of turn. Untap that creature." — two or more clauses on
     * one printed line, which the SDK models as one `CompositeEffect`.
     *
     * **A target is declared at its first mention, which is not always the first clause.** English
     * introduces a referent before it refers back to one, so the requirement belongs to the clause
     * that names it and every later one is either self-contained or a [Continuations] clause reading
     * the slot that clause declared. Fleshformer is what a line looks like when the introducing
     * clause is *second*: "~ gets +2/+2 and gains fear until end of turn. Target creature gets -2/-2
     * until end of turn."
     *
     * `match` therefore looks for the owning clause rather than assuming index 0 — but it decides by
     * *printability*, not by preference: a clause that needs the requirement cannot print without
     * it, and one that does not cannot print with it, because every rule here reconstructs the whole
     * script and compares. At most one position can satisfy both, so the split stays deterministic
     * and a model no position can print declines rather than being guessed at.
     *
     * The run's separator is the empty string because each tail carries its own; see [tail].
     *
     * The shape is a function rather than a rule because a line is not the only thing built out of
     * clauses joined this way: a gate's consequence is too, and it joins a *narrower* vocabulary
     * (see [gatedConsequence]). One shape, two members — which is when this file factors.
     */
    private fun clauseRun(
        first: Phrase<CardScript>,
        later: Phrase<CardScript>,
        name: String,
    ): Phrase<CardScript> = phrase("{first}{rest}", name = name) {
        slot("first", first)
        slot("rest", separated(name, tailsOf(later, name), separator = "", min = 1))
        build { merge(listOf(it.value<CardScript>("first")) + it.value<List<CardScript>>("rest")) }
        match { script ->
            val composite = script.spellEffect as? CompositeEffect ?: return@match null
            if (composite.effects.size < 2) return@match null
            if (composite != CompositeEffect(composite.effects)) return@match null
            val parts = split(composite.effects, script.targetRequirements) { candidate ->
                merge(candidate) == script && printable(candidate, first, later)
            } ?: return@match null
            bind("first" to parts.first(), "rest" to parts.drop(1))
        }
    }

    /**
     * "You may [action]. If you do, [inner]." — both clauses under the choice, the second gated on
     * the first. Null when the SDK could not tell whether the action happened, or when both sides
     * declare a target; see [Cascade]'s `mayDoClause`.
     *
     * Discarding your hand is the one action whose criterion is not the inferred one: it can be
     * done with no cards in it (the official ruling on Narset, Jeskai Waymaster, 2025-04-04), so
     * the consequence happens whenever the player chose to, which is `SuccessCriterion.Always` —
     * the spelling Narset, Vaultguard Trooper and Sauron already carry. Auto would read an empty
     * hand's discard as not done and skip the draw.
     */
    private fun mayDo(action: CardScript, inner: CardScript): CardScript? {
        val actionEffect = action.spellEffect ?: return null
        val innerEffect = inner.spellEffect ?: return null
        if (action != CardScript(spellEffect = actionEffect, targetRequirements = action.targetRequirements)) return null
        if (inner != CardScript(spellEffect = innerEffect, targetRequirements = inner.targetRequirements)) return null
        if (action.targetRequirements.isNotEmpty() && inner.targetRequirements.isNotEmpty()) return null
        val criterion = if (actionEffect == Patterns.Hand.discardHand()) {
            SuccessCriterion.Always
        } else {
            SuccessCriterion.Auto.takeIf { it.canInfer(actionEffect) } ?: return null
        }
        return CardScript(
            spellEffect = Effects.May(Effects.IfYouDo(actionEffect, innerEffect, successCriterion = criterion)),
            targetRequirements = action.targetRequirements + inner.targetRequirements,
        )
    }

    /** Re-wrap a clause's effect, keeping the targets it declared. Shared by the two wrappers. */
    private fun wrap(inner: CardScript, wrapper: (Effect) -> Effect): CardScript? {
        val effect = inner.spellEffect ?: return null
        if (inner != CardScript(spellEffect = effect, targetRequirements = inner.targetRequirements)) return null
        return CardScript(spellEffect = wrapper(effect), targetRequirements = inner.targetRequirements)
    }

    /**
     * The line's clauses, with requirement `k` attached to the clause `owners[k]` names and renamed
     * back to the [Targets.SLOT] the clause's own rule minted.
     *
     * Null when a requirement cannot be given back its clause-local name — see [Slots.rename], which
     * fails closed rather than guessing.
     */
    private fun clauseParts(
        effects: List<Effect>,
        requirements: List<TargetRequirement>,
        owners: List<Int>,
    ): List<CardScript>? = effects.mapIndexed { index, effect ->
        val mine = requirements.indices.filter { owners[it] == index }
        val part = CardScript(
            spellEffect = effect,
            targetRequirements = mine.map { requirements[it] },
        )
        val slot = mine.singleOrNull() ?: return@mapIndexed if (mine.isEmpty()) part else null
        // [renumbered]'s inverse, prior target first: the slot declared before this clause's own
        // goes back to [Targets.PRIOR], which is a no-op for every clause that does not read it.
        val prior = if (slot == 0) part else Slots.rename(part, Targets.slot(slot - 1), Targets.PRIOR) ?: return null
        Slots.rename(prior, Targets.slot(slot), Targets.SLOT) ?: return null
    }.map { it ?: return null }

    /**
     * Find the split of [effects] whose clauses [accept]s, by trying every way the line's
     * requirements could have been introduced.
     *
     * **A target is declared at its first mention**, so a distribution is a strictly increasing list
     * of clause indices — requirement `k` is introduced no earlier than requirement `k-1`, and no
     * clause introduces two, because no rule in this grammar declares two. Within that, the split is
     * decided by *printability* rather than by preference, exactly as the one-requirement version
     * was: a clause that needs a requirement cannot print without it and one that does not cannot
     * print with it, so at most one distribution satisfies [accept] and a model no distribution can
     * print declines rather than being guessed at.
     *
     * The search is bounded by the line: two requirements over four clauses is six candidates, and
     * the corpus's longest is two.
     */
    private fun split(
        effects: List<Effect>,
        requirements: List<TargetRequirement>,
        accept: (List<CardScript>) -> Boolean,
    ): List<CardScript>? {
        fun search(next: Int, from: Int, chosen: List<Int>): List<CardScript>? {
            if (next == requirements.size) {
                val parts = clauseParts(effects, requirements, chosen) ?: return null
                return parts.takeIf(accept)
            }
            for (clause in from until effects.size) {
                search(next + 1, clause + 1, chosen + clause)?.let { return it }
            }
            return null
        }
        return search(0, 0, emptyList())
    }

    /** True when every clause of a split can be printed from the position it sits in. */
    private fun printable(
        parts: List<CardScript>,
        first: Phrase<CardScript>,
        later: Phrase<CardScript>,
    ): Boolean = first.unparse(parts.first()) != null && parts.drop(1).all { later.unparse(it) != null }

    /**
     * Fold clause scripts into the one script the line denotes, or null when they cannot be one.
     *
     * A clause may contribute a spell effect and the targets it declared and nothing else; anything
     * more is content this fold would silently drop, so it refuses instead.
     *
     * ### Two clauses that each declare a target are numbered, not refused
     *
     * "Destroy target land. ~ deals 13 damage to target creature." is two clauses that each parse on
     * their own and each call their slot [Targets.SLOT], because that is the only name any rule in
     * this grammar mints. Folding them unchanged would give one script two requirements with one
     * name and two effects reading it — a model in which the second target cannot be referred to —
     * and this fold used to refuse rather than invent a name, naming a slot-name **generator** in
     * [Targets] as the gap. The generator has been there since the Legions band; [renumbered] is its
     * first caller.
     *
     * The numbering is positional and the first declarer keeps the bare name, so a line with one
     * target — every line the grammar read before this — folds through exactly the code it did.
     *
     * ### A pronoun and a second target cannot be read together
     *
     * A clause that declares nothing and still reads [Targets.SLOT] is a [Continuations] clause: "…
     * **Untap that creature**." means the target an earlier clause introduced, and this grammar
     * reads it as the *first* slot. With a second declared target English resolves the pronoun to
     * the most recent mention instead, so the two readings come apart and nothing in the printed
     * line decides between them. The fold refuses, which is the same fail-closed answer it gave
     * before — narrowed from every second target to the one case that is genuinely undetermined.
     */
    private fun merge(parts: List<CardScript>): CardScript? {
        val numbered = renumbered(parts) ?: return null
        val effects = numbered.map { part ->
            val effect = part.spellEffect ?: return null
            if (part != CardScript(spellEffect = effect, targetRequirements = part.targetRequirements)) return null
            effect
        }
        return CardScript(
            spellEffect = if (effects.size == 1) effects.single() else Effects.Composite(effects),
            targetRequirements = numbered.flatMap { it.targetRequirements },
        )
    }

    /**
     * Give each declaring clause the slot name its position in the line implies — [merge]'s first
     * step, and [clauseParts]' inverse.
     *
     * See [merge] for why the numbering exists and why a pronoun clause beside a second target
     * refuses. No rule declares two targets in one clause, so a clause carrying more than one is a
     * shape this fold has never seen and declines rather than numbers.
     */
    private fun renumbered(parts: List<CardScript>): List<CardScript>? {
        val declarers = parts.count { it.targetRequirements.isNotEmpty() }
        val refersWithoutDeclaring =
            parts.any { it.targetRequirements.isEmpty() && Slots.references(it, Targets.SLOT) }
        // A pronoun with nothing to point at is not a model. "…~ becomes a 3/2 blue and black
        // Elemental creature. It's still a land. It can't be blocked this turn." — Creeping Tar Pit
        // — spells "it" about the permanent the same clause animated, and this position reads the
        // pronoun as the target; with no target declared anywhere on the line, the reading is a
        // dangling reference that would round-trip byte-perfectly while meaning the wrong
        // permanent. Nine lines print that shape. Refusing them is why [SelfSteps.continuing] can
        // be the whole retargetable vocabulary rather than the subset nobody had misread yet.
        if (refersWithoutDeclaring && declarers != 1) return null
        // **A characteristic read off "the target" needs the target to *be* an object.**
        //
        // `EffectTarget.ContextTarget(0)` is an ordinal into the line's requirements, so unlike the
        // pronoun it is invisible to [Slots.references] and the guard above never sees it. Two ways
        // it goes wrong, and the second is the one the differential caught. A line that declares no
        // target at all leaves the reference dangling. And a line that declares a *player* — "Target
        // opponent sacrifices a creature of their choice. You gain life equal to that creature's
        // toughness." (Tribute to Hunger) — reads the opponent's toughness, because the noun the
        // possessive names is the creature they sacrificed and the SDK spells that
        // `EffectTarget.SacrificedAsCost`. Both round-trip byte-perfectly while meaning a different
        // object, which is the class of bug this module's fail-closed rule exists for.
        //
        // The list is an allow-list rather than a list of the player requirements, so a requirement
        // the SDK adds later has to be admitted on purpose. The sacrificed-object anaphor is a
        // position of its own and is not written yet; until it is, the lines that name it decline
        // rather than read as the target — 26 of them, which is the family the tail ranking keys
        // this band's own residue onto.
        if (parts.any { Slots.readsPropertyOf(it, entity = "Target") }) {
            val declared = parts.flatMap { it.targetRequirements }.singleOrNull() ?: return null
            val isObject = declared is TargetObject || declared is TargetCreatureOrPlaneswalker
            if (!isObject) return null
        }
        // **"Another" after a first target is about that target, not about the source.** "Target
        // creature gets +2/+2 until end of turn. Another target creature gets -2/-2 until end of
        // turn." (Drooling Groodion) and "Up to one other target creature gets +1/+1" after a first
        // target (Mabel's Mettle) contrast the second target with the first — the SDK's
        // `TargetOther`, distinct from earlier targets of the same ability — while the quantifier
        // rows read "another" as `excludeSelf`, which is right only when it is the line's one target.
        // Both round-trip, and the second would let one creature take both halves. So a
        // self-excluding requirement anywhere but first refuses, and the line declines.
        val declared = parts.flatMap { it.targetRequirements }
        if (declared.drop(1).any { (it as? TargetObject)?.filter?.excludeSelf == true }) return null
        // **"That player" beside a declared target is about that target.** The [Hand] and damage
        // rows read "that player" as the player the trigger named, which is the only reading when
        // the line declares nothing. "~ deals 2 damage to target player. That player discards two
        // cards." (Ozai's Cruelty) names the target instead, and "return target permanent to its
        // owner's hand, then that player discards a card" names the target's owner — and both
        // round-trip as the triggering player, which on a spell is no one. The SDK spells the first
        // as the bound slot and the second as a third thing, so the run declines rather than choose.
        if (declared.isNotEmpty() && parts.any { Slots.namesPlayer(it, "TriggeringPlayer") }) return null
        // **"Its controller" needs one permanent to be the controller of.** "Destroy target creature.
        // Its controller creates a 3/3 green Beast creature token." reads the token's recipient as
        // `EffectTarget.TargetController`, which, like `ContextTarget(0)`, names no slot and so is
        // invisible to the pronoun guard above. After a player target there is no controller to
        // name, after two targets the model cannot say which one's, and after a spell the cards
        // that print it (An Offer You Can't Refuse) order the token before the counter so the
        // spell's controller is still readable — a different model from the printed order. So the
        // line must declare exactly one permanent target, and anything else declines.
        if (parts.any { Slots.namesPlayer(it, "TargetController") }) {
            val single = declared.singleOrNull() ?: return null
            Targets.targetedFilter(single) ?: return null
            if (single is TargetObject && (single.count != 1 || single.filter.zone != Zone.BATTLEFIELD)) return null
        }
        var index = 0
        return parts.map { part ->
            if (part.targetRequirements.isEmpty()) {
                return@map part.takeUnless { Slots.references(it, Targets.PRIOR) } ?: return null
            }
            if (part.targetRequirements.size > 1) return null
            val own = Slots.rename(part, Targets.SLOT, Targets.slot(index++)) ?: return null
            // A clause that names the target before its own (Swift Kick's "It fights target
            // creature …") — see [Targets.PRIOR]. In first position there is nothing to name.
            if (!Slots.references(own, Targets.PRIOR)) return@map own
            if (index < 2) return null
            Slots.rename(own, Targets.PRIOR, Targets.slot(index - 2)) ?: return null
        }
    }

    /**
     * A clause run with one more clause after it, flattened — the fold [runEndingInScopedClause]
     * needs and [merge] cannot give it, because the head is already *one* script holding a
     * composite rather than the list of clauses it came from.
     *
     * Flat, never nested: a card carries `Composite[A, B, gated]`, and a `Composite[Composite[A, B],
     * gated]` is a model no card holds and nothing else could print. The guards are [merge]'s own —
     * a clause contributes an effect and the targets it declared and nothing else.
     *
     * **This one keeps the one-declarer restriction [merge] no longer has**, and it is not an
     * oversight: a scoped clause takes the whole rest of the sentence as its consequence, so a
     * target declared on the other side of the join has two readings — inside the condition's scope
     * or outside it — and no word in the printed line chooses. The numbering [merge] introduces is
     * about *naming* two targets, not about deciding what a condition covers.
     */
    private fun appendClause(head: CardScript, last: CardScript): CardScript? {
        val headEffect = head.spellEffect ?: return null
        val lastEffect = last.spellEffect ?: return null
        if (head != CardScript(spellEffect = headEffect, targetRequirements = head.targetRequirements)) return null
        if (last != CardScript(spellEffect = lastEffect, targetRequirements = last.targetRequirements)) return null
        if (head.targetRequirements.isNotEmpty() && last.targetRequirements.isNotEmpty()) return null
        // [merge]'s "that player" guard, for the same reason: "Target opponent discards a card. If
        // you control a Demon, that player loses 3 life." (Scroll of Griselbrand) names the target.
        val declares = head.targetRequirements.isNotEmpty() || last.targetRequirements.isNotEmpty()
        if (declares && listOf(head, last).any { Slots.namesPlayer(it, "TriggeringPlayer") }) return null
        val headEffects = (headEffect as? CompositeEffect)
            ?.takeIf { it == CompositeEffect(it.effects) }
            ?.effects
            ?: listOf(headEffect)
        return CardScript(
            spellEffect = Effects.Composite(headEffects + lastEffect),
            targetRequirements = head.targetRequirements + last.targetRequirements,
        )
    }

    /**
     * The whole clause cascade — atoms, the wrappers, the joins, the sentence — over **one** anaphor
     * vocabulary.
     *
     * A class rather than a run of `val`s because there are two instances of it and they differ in
     * exactly one place: what "it" points at. See [SelfSteps] for why a filtered trigger reads the
     * pronoun as the object its filter matched, and why registering both readings in one cascade
     * would be two models for one text rather than a choice. Everything above this line — every
     * atom, every leaf, every filter — is shared between the two; only the ~dozen combinators here
     * are built twice.
     *
     * @param tag suffixes the rule names so an ambiguity diagnostic can say which cascade it found.
     * @param condition the condition vocabulary [conditionalClause] slots — [Conditions.condition]
     *   everywhere but a spell's own text, which names itself; see [spellCascade].
     * @param gateMayTarget whether a consequence under the given condition may declare targets of
     *   its own; false only for kicker in a spell, see [spellCascade].
     */
    private class Cascade(
        anaphora: List<Phrase<CardScript>>,
        val tag: String,
        positionScoped: List<Phrase<CardScript>> = emptyList(),
        private val condition: Phrase<Condition> = Conditions.condition,
        private val gateMayTarget: (Condition) -> Boolean = { true },
    ) {

        /**
         * The atoms alone, for the rules that wrap or join clauses without being one.
         *
         * Declared before everything built from it — initializers run in declaration order, and a
         * `val` reaching a later one reads a null out of a half-initialized instance.
         */
        private val atom: Phrase<CardScript> = oneOf("a spell effect$tag", nonAnaphoric + anaphora + positionScoped)

        /**
         * The clauses a *gate's consequence* can be made of — atoms and [Continuations], joined.
         *
         * Deliberately narrower than [laterClause]: no gate wrapper is a member, so a consequence
         * can never contain a second gate. That is what makes the scope unambiguous. "You may pay
         * {B}. If you do, target player loses 2 life and you gain 2 life." has exactly one reading
         * — the gate owns the whole sentence — because the outer run cannot split at " and " (a
         * gate is not a member of [simpleClause] or [laterClause]) and this run cannot open a
         * second gate. Registering a gate in both places would give one text two models, which is
         * the hard ambiguity the design says never to resolve by ordering an alternation.
         *
         * This is also the reading Oracle templating intends: "If you do," introduces the
         * *consequence* of the payment, and Extort's own reminder text is the worked example — "you
         * may pay {W/B}. If you do, each opponent loses 1 life and you gain that much life." —
         * where both halves of the join plainly depend on the payment.
         */
        private val laterAtom: Phrase<CardScript> = oneOf(
            "a later spell effect$tag",
            nonAnaphoric + Continuations.all + targetLifeByProperty + targetControllerLosesLife + positionScoped,
        )

        private val gatedConsequence: Phrase<CardScript> = oneOf(
            "a gated consequence$tag",
            atom,
            clauseRun(atom, laterAtom, name = "several gated clauses$tag"),
        )

        /**
         * "You may draw a card." — the controller chooses whether the clause happens.
         *
         * Wrapping rather than a vocabulary of its own, so every clause the grammar can read is
         * optional-able for free. Note that a *triggered* ability spells the same English with its
         * own `optional` flag instead; [Triggers] lowers this wrapper into that field, which is
         * what keeps one printed form for the two SDK spellings.
         */
        private val mayClause: Phrase<CardScript> = phrase("you may {inner}", name = "you may$tag") {
            slot("inner", atom)
            build { bindings -> wrap(bindings.value("inner")) { Effects.May(it) } }
            match { script ->
                val gated = script.spellEffect as? GatedEffect ?: return@match null
                if (gated.gate !is Gate.MayDecide) return@match null
                val inner = CardScript(spellEffect = gated.then, targetRequirements = script.targetRequirements)
                if (wrap(inner) { Effects.May(it) } != script) return@match null
                bind("inner" to inner)
            }
        }

        /**
         * "…sacrifice it **at end of combat**." — Dorothea and Mardu Blazebringer; "…destroy that
         * creature at end of combat." — the old deathtouch templating; "…remove a +1/+1 counter
         * from it at end of combat." — Fire Ants and the fading attackers. "…at the beginning of
         * the next end step." and "…at the beginning of the next turn's upkeep." are the same rider
         * over a different step.
         *
         * A wrapper for [mayClause]'s reason: the clause says *what* happens and the rider says
         * *when*, so writing it into each verb's template would be one rule per verb for a phrase
         * that composes with all of them. `CreateDelayedTriggerEffect` is the SDK's own shape for
         * that split — a step and the effect it defers — and CR 603.7a is the rule it spells: the
         * delayed trigger is created on resolution and fires once, at the step the surface names.
         * Each surface is a row rather than a slot over `Step`, because the surfaces are not one
         * phrase with a word in it: the upkeep row also carries `NEXT_TURN` timing, which no other
         * row does.
         *
         * [inner] is the clause vocabulary of the position the rider sits in. First in a line it is
         * [atom], where "it" is the source; later in a line it is [laterAtom] plus the source's
         * *name*, with no source pronoun, for [laterClause]'s reason — after "Create a 1/1 red Pirate
         * creature token…" the "it" of "Exile it at the beginning of the next end step" is the
         * token, and after "Target creature you control gains flying…" (Krovikan Elementalist) it is
         * that creature. Reading either as the source exiled or sacrificed the card itself. The token
         * cleanups are [Tokens]' own rows instead.
         */
        private fun delayedAt(
            inner: Phrase<CardScript>,
            position: String,
            surface: String,
            step: Step,
            timing: DelayedTriggerTiming = DelayedTriggerTiming.CURRENT_TURN_OR_LATER,
        ): Phrase<CardScript> = phrase("{inner} $surface", name = "$surface$position$tag") {
            slot("inner", inner)
            fun scriptFor(inner: CardScript): CardScript? =
                wrap(inner) { CreateDelayedTriggerEffect(step = step, effect = it, timing = timing) }
            build { bindings -> scriptFor(bindings.value("inner")) }
            match { script ->
                val delayed = script.spellEffect as? CreateDelayedTriggerEffect ?: return@match null
                val inner = CardScript(spellEffect = delayed.effect, targetRequirements = script.targetRequirements)
                if (scriptFor(inner) != script) return@match null
                bind("inner" to inner)
            }
        }

        private fun delayedClause(inner: Phrase<CardScript>, position: String): Phrase<CardScript> = oneOf(
            "a delayed effect$position$tag",
            listOf(
                delayedAt(inner, position, "at end of combat", Step.END_COMBAT),
                delayedAt(inner, position, "at the beginning of the next end step", Step.END),
                delayedAt(
                    inner,
                    position,
                    "at the beginning of the next turn's upkeep",
                    Step.UPKEEP,
                    timing = DelayedTriggerTiming.NEXT_TURN,
                ),
            ),
        )

        private val delayedClause: Phrase<CardScript> = delayedClause(atom, "")

        private val laterDelayedClause: Phrase<CardScript> = delayedClause(
            oneOf("a later delayed effect$tag", listOf(laterAtom, SelfSteps.sacrificeNamed) + SelfSteps.named),
            ", later",
        )

        /**
         * "You may pay {B}{B}{B}. If you do, return it to your hand." — Ghastly Remains, Skirk
         * Drill Sergeant, and Hollow Specter's `{X}` sibling.
         *
         * Two printed sentences and one wrapper, because the second is the *consequence* of the
         * first: `Gate.MayPay` holds both the cost and what follows, so there is nothing for
         * [sequenceClause] to split. A wrapper for the same reason [mayClause] is one — every
         * clause the grammar can read becomes payable-for at no cost.
         *
         * The `{X}` form is a separate rule rather than a mana cost that happens to be `{X}`: the
         * model is a different gate, because the player chooses the number rather than paying a
         * printed one. The printed symbol is the same either way, so the mana rule **refuses `{X}`
         * outright** — without that, Decree of Justice's cycling trigger has two readings with two
         * different models, which is the hard ambiguity the design says never to resolve by
         * ordering an alternation.
         */
        private val payX: ManaCost = ManaCost.parse("{X}")

        private val mayPayClauses: List<Phrase<CardScript>> = listOf(
            phrase("you may pay {cost}. if you do, {inner}", name = "you may pay a cost$tag") {
                slot("cost", Primitives.manaCost)
                slot("inner", gatedConsequence)
                build { bindings ->
                    val cost = bindings.value<ManaCost>("cost")
                    if (cost == payX) return@build null
                    wrap(bindings.value("inner")) { Effects.MayPay(cost, it) }
                }
                match { script ->
                    val gated = script.spellEffect as? GatedEffect ?: return@match null
                    val gate = gated.gate as? Gate.MayPay ?: return@match null
                    val cost = (gate.cost as? PayManaCostEffect)?.cost ?: return@match null
                    if (cost == payX) return@match null
                    val inner = CardScript(spellEffect = gated.then, targetRequirements = script.targetRequirements)
                    if (wrap(inner) { Effects.MayPay(cost, it) } != script) return@match null
                    bind("cost" to cost, "inner" to inner)
                }
            },
            phrase("you may pay {X}. if you do, {inner}", name = "you may pay X$tag") {
                slot("inner", gatedConsequence)
                build { bindings -> wrap(bindings.value("inner")) { Effects.MayPayX(it) } }
                match { script ->
                    val gated = script.spellEffect as? GatedEffect ?: return@match null
                    if (gated.gate !is Gate.MayPayX) return@match null
                    val inner = CardScript(spellEffect = gated.then, targetRequirements = script.targetRequirements)
                    if (wrap(inner) { Effects.MayPayX(it) } != script) return@match null
                    bind("inner" to inner)
                }
            },
        )

        /**
         * "You may discard a card. If you do, draw a card." — Rescue Leopard, Witch's Mark, and the
         * rummaging, sacrificing, exiling "if you do" the rest of the corpus prints.
         *
         * The pay-gates' shape with an *action* where the cost was: `Effects.IfYouDo` gates the
         * consequence on the action having happened, and `Effects.May` puts the choice around both,
         * which is the spelling the card facade's own KDoc gives this sentence. The two are not
         * `May(A then B)`: an empty hand still "may discard" and then draws, where
         * "if you do" asks whether the discard was actually performed.
         *
         * The criterion is derived, never slotted: the one the SDK infers (`SuccessCriterion.Auto`),
         * over an action it can infer it from — a terminal zone move — and `Always` for discarding
         * your hand, which a ruling makes doable with an empty hand (see [mayDo]). An action Auto
         * cannot read would be a card the validator refuses to load, so it declines.
         *
         * Sentence-terminal and one-declarer for [conditionalClause]'s reason: the consequence runs
         * to the end of the sentence, and a target on either side of the gate has one reading only
         * when the other side declares none.
         */
        private val mayDoClause: Phrase<CardScript> =
            phrase("you may {action}. if you do, {inner}", name = "you may do an action$tag") {
                slot("action", atom)
                slot("inner", gatedConsequence)
                build { bindings -> mayDo(bindings.value("action"), bindings.value("inner")) }
                match { script ->
                    val may = script.spellEffect as? GatedEffect ?: return@match null
                    if (may.gate !is Gate.MayDecide) return@match null
                    val gated = may.then as? GatedEffect ?: return@match null
                    val gate = gated.gate as? Gate.DoAction ?: return@match null
                    val requirements = script.targetRequirements
                    val splits = if (requirements.isEmpty()) listOf(emptyList<TargetRequirement>() to requirements)
                    else listOf(requirements to emptyList(), emptyList<TargetRequirement>() to requirements)
                    val (action, inner) = splits.asSequence()
                        .map { (own, rest) ->
                            CardScript(spellEffect = gate.action, targetRequirements = own) to
                                CardScript(spellEffect = gated.then, targetRequirements = rest)
                        }
                        .firstOrNull { (action, inner) ->
                            mayDo(action, inner) == script &&
                                atom.unparse(action) != null && gatedConsequence.unparse(inner) != null
                        } ?: return@match null
                    bind("action" to action, "inner" to inner)
                }
            }

        /**
         * "If an opponent controls more lands than you, search your library for …" — Gift of
         * Estates.
         *
         * The SDK lowers a spell's `condition` into a `Effects.If` wrapping the whole
         * effect, so this is a wrapper for the same reason [mayClause] is one, and the condition is
         * the slot. The condition vocabulary is [Conditions].
         *
         * **Its consequence is a clause run, and the rule is sentence-terminal** — both halves of
         * the same property the pay-gates have, and for the same reason. "If you control three or
         * more creatures, this creature gets +1/+1 until end of turn and you gain 1 life." states
         * one condition over the whole sentence; reading it as a gate on the first clause with the
         * second joined after would round-trip byte-exactly and mean something else. Inside a
         * trigger it would mean something else *in the rules*, too: [Triggers] lifts a top-level
         * gate into `interveningIf`, which CR 603.4 re-checks on resolution, and a gate buried under
         * a `Composite` is not top-level, so the ability would silently lose its intervening-if.
         * Leonin Vanguard is the card the differential caught doing exactly that.
         *
         * So the rule moves out of [simpleClause] and [laterClause] into [clause], where the full
         * stop is the only thing that can follow it, and its slot is [gatedConsequence] — which
         * admits no second gate, so the scope has exactly one reading.
         */
        private val conditionalClause: Phrase<CardScript> =
            phrase("if {cond}, {inner}", name = "a conditional clause$tag") {
                slot("cond", condition)
                slot("inner", gatedConsequence)
                build { bindings ->
                    val condition = bindings.value<Condition>("cond")
                    val inner = bindings.value<CardScript>("inner")
                    if (inner.targetRequirements.isNotEmpty() && !gateMayTarget(condition)) return@build null
                    wrap(inner) { Effects.If(condition, it) }
                }
                match { script ->
                    val gated = script.spellEffect as? GatedEffect ?: return@match null
                    val gate = gated.gate as? Gate.WhenCondition ?: return@match null
                    val inner = CardScript(spellEffect = gated.then, targetRequirements = script.targetRequirements)
                    if (inner.targetRequirements.isNotEmpty() && !gateMayTarget(gate.condition)) return@match null
                    if (wrap(inner) { Effects.If(gate.condition, it) } != script) return@match null
                    bind("cond" to gate.condition, "inner" to inner)
                }
            }

        /**
         * One self-contained clause: an atom, or an atom under a wrapper.
         *
         * The **pay-gates are not members**, and that omission is the rule that fixes their scope.
         * A clause that can start a run can also be followed by a tail, and a gate that could be
         * followed by a tail would read "You may pay {B}. If you do, A and B." two ways — the gate
         * over `A` with `B` joined after it, or the gate over both. See [gatedConsequence]; the
         * gates are offered at [clause] instead, where the sentence's full stop is the only thing
         * that can follow them.
         */
        private val simpleClause: Phrase<CardScript> =
            oneOf("a spell effect$tag", nonAnaphoric + anaphora + positionScoped + mayClause + delayedClause)

        /**
         * A clause that can only be a *later* one: it refers back to something an earlier clause
         * introduced, so it declares nothing of its own.
         */
        private val laterClause: Phrase<CardScript> = oneOf(
            "a later spell effect$tag",
            // Everything except the source *pronoun*: once a clause has introduced a target, "it"
            // means that target, and [Continuations] owns the pronoun from here on. See
            // [SelfSteps.anaphoric]. The source's *name* is a different matter — `~` denotes the
            // card in any sentence and no earlier mention can capture it — so [SelfSteps.named] is
            // a member here, which is what lets "Draw a card. Put a +1/+1 counter on ~." and
            // "{T}: Add {C}. Put a point counter on ~." read at all.
            nonAnaphoric + mayClause + laterDelayedClause + positionScoped +
                Continuations.all + targetLifeByProperty + targetControllerLosesLife + SelfSteps.named,
        )

        /** A whole line's clauses, joined. The shape and its KDoc are [clauseRun]. */
        private val sequenceClause: Phrase<CardScript> =
            clauseRun(simpleClause, laterClause, name = "several clauses$tag")

        /**
         * "Counter target spell. **If you control a blue creature, draw a card, then discard a
         * card.**" — a run of ordinary clauses that *ends* in a scoped one.
         *
         * A scoped clause takes the rest of the sentence as its consequence, which is what makes it
         * unavailable as an ordinary run member: "if X, A, then B" would be the condition over both
         * clauses, or over A with B joined after it, and no ordering of an alternation is allowed to
         * decide that. But a line may still *end* in one, and this rule is that position — the
         * scoped clause is the last slot of the phrase, so nothing can follow it and the second
         * reading has nowhere to come from.
         *
         * The head is [clause]'s ordinary vocabulary, so the twelve cards this shape covers keep the
         * whole effect grammar in front of the condition; only the join is fixed, at the full stop
         * the condition's own sentence opens on.
         */
        private val runEndingInScopedClause: Phrase<CardScript> =
            phrase("{head}. {scoped}", name = "clauses ending in a scoped clause$tag") {
                slot("head", oneOf("a clause run$tag", simpleClause, sequenceClause))
                slot("scoped", conditionalClause)
                build { bindings ->
                    appendClause(bindings.value("head"), bindings.value("scoped"))
                }
                match { script ->
                    val composite = script.spellEffect as? CompositeEffect ?: return@match null
                    val effects = composite.effects
                    if (effects.size < 2) return@match null
                    if (composite != CompositeEffect(effects)) return@match null
                    // Which clause declared the line's targets is decided by printability, exactly
                    // as in [clauseRun]: at most one split can print from both positions. A split
                    // that hands out two requirements never gets past [appendClause], which keeps
                    // its one-declarer guard — a scoped clause takes the rest of the sentence, and
                    // whether its own target is inside or outside that scope is not in the text.
                    val parts = split(effects, script.targetRequirements) { candidate ->
                        val scoped = candidate.last()
                        merge(candidate) == script &&
                            conditionalClause.unparse(scoped) != null &&
                            merge(candidate.dropLast(1))?.let { head ->
                                appendClause(head, scoped) == script &&
                                    (simpleClause.unparse(head) != null || sequenceClause.unparse(head) != null)
                            } == true
                    } ?: return@match null
                    val scoped = parts.last()
                    val head = merge(parts.dropLast(1)) ?: return@match null
                    bind("head" to head, "scoped" to scoped)
                }
            }

        /**
         * Everything one clause position can hold.
         *
         * The pay-gates and the conditional sit here rather than in [simpleClause] because they are
         * sentence-terminal: their consequence runs to the end of the sentence, so nothing can be
         * joined after one. See [gatedConsequence] and [runEndingInScopedClause].
         *
         * [drawAndLoseLife] sits here for a different reason: it is already a run of two clauses,
         * so joined to a third ("Surveil 1, then you draw a card and lose 1 life.") it would fold
         * into a *nested* composite — a model no card carries and nothing can print. Offered only
         * as a whole clause, it denotes exactly the flat sequence the full-stop spelling builds.
         */
        private val clause: Phrase<CardScript> =
            oneOf(
                "a clause position$tag",
                listOf(simpleClause, sequenceClause, conditionalClause, runEndingInScopedClause, mayDoClause) +
                    mayPayClauses + drawAndLoseLife,
            )

        /** One clause and the stop that ends it — what a whole effect line is. */
        private val sentence: Phrase<CardScript> = phrase("{clause}.", name = "a sentence$tag") {
            slot("clause", clause)
            build { it.value("clause") }
            match { bind("clause" to it) }
        }

        /**
         * What a spell's whole effect text denotes, modes aside: one sentence, or a clause that ends
         * itself.
         *
         * [sentence] spells the full stop, which is right for every clause whose text ends on one.
         * A clause ending *inside a quotation* does not — "…gains "This creature can't attack ….""
         * closes on a quote mark — so those are offered beside it rather than inside it, and the
         * two are disjoint by their last character.
         */
        private val plainStep: Phrase<CardScript> =
            oneOf("a spell effect line$tag", listOf(sentence) + Combat.selfTerminatingClauses)

        /**
         * …and with the modes on top.
         *
         * [Modal] reads the bullets as *sentences* rather than as steps, which is what keeps a mode
         * from being modal — and, mechanically, what keeps this `val` constructible: a family
         * reaching the rule it is a member of is left recursion. Offered here rather than inside
         * [clause] because a modal block is sentence-terminal in the strongest sense — its last
         * bullet carries the line's last full stop, so there is nothing a join could follow it with.
         */
        val step: Phrase<CardScript> =
            oneOf("a spell effect line$tag", listOf(plainStep) + Modal.clauses(sentence, tag))
    }

    private val sourceCascade =
        Cascade(SelfSteps.anaphoric + sourceLifeByProperty + sourceDamageByProperty, tag = "")

    /**
     * The cascade an instant's or sorcery's own text takes — [sourceCascade] with the condition
     * vocabulary a spell speaks: "If **this spell** was kicked, …" where an ability says "if **it**
     * was kicked". The difference is the subject's spelling and nothing else, which is why it is an
     * instantiation and not a branch: both forms are `WasKicked`, so registering both in one cascade
     * would be two printers for one model. See [Conditions.kicked].
     *
     * **A kicked consequence that declares a target declines here.** CR 702.33g: a target in the
     * part of a spell that applies only if it was kicked is chosen only if it was kicked —
     * otherwise "the spell is cast as if it did not have those targets". `Effects.If` over an
     * ordinary requirement says the opposite: the target is chosen on every cast and the gate only
     * decides whether it is used. The SDK spells the rule with `kickerTarget` / `kickerEffect`,
     * a whole second branch of the spell, which no rule here builds yet; until one does, the line
     * is a decline and not a reading. Probe is the card the differential surfaced it on. A
     * permanent's "if it was kicked" needs no guard: there it is an intervening-if, and a trigger
     * whose condition fails never goes on the stack to choose anything (CR 603.4).
     */
    private val spellCascade =
        Cascade(
            SelfSteps.anaphoric + sourceLifeByProperty + sourceDamageByProperty,
            tag = " in a spell",
            condition = Conditions.spellCondition,
            gateMayTarget = { it != SdkConditions.WasKicked },
        )

    /** The cascade a filtered trigger's effect takes; see [SelfSteps.triggering]. */
    private val triggeredCascade =
        Cascade(
            SelfSteps.triggering + triggeringLifeByProperty + triggeringDamageByProperty,
            tag = " in a filtered trigger",
        )

    /**
     * The cascade a **damage** trigger's effect takes — the source anaphor, plus the clauses whose
     * count is "that many", meaning the damage the event just reported.
     *
     * The third instance, and the first whose extra vocabulary is a *quantity* anaphor rather than
     * an object one. Its argument is [Tokens.damageClauses]' and the mechanism is the same one
     * [triggeredCascade] uses: a phrase whose meaning is fixed by the sentence above it is
     * registered only where that sentence can be seen, because the distinction exists at parse time
     * and no remap on the built ability could recover it.
     *
     * `positionScoped` rather than `anaphora` because these clauses belong in a *later* position
     * too — "create that many 1/1 white Bird creature tokens, then put a +1/+1 counter on ~"
     * (Falcon and Redwing) — while the object anaphors deliberately do not, [Continuations] owning
     * that position.
     */
    private val damageCascade =
        Cascade(
            SelfSteps.anaphoric + sourceLifeByProperty + sourceDamageByProperty,
            tag = " after damage",
            positionScoped = Tokens.damageClauses,
        )

    /**
     * The cascade a damage trigger **on the attached creature** takes — "Whenever enchanted
     * creature deals combat damage to a player, …" — which is [damageCascade] without the source
     * pronoun.
     *
     * The event's subject is the creature the Aura or Equipment is attached to, not the source, so
     * "it" in the payoff (Pain for All's "it deals that much damage") would read as `~` through
     * [SelfSteps.anaphoric] and build a model that means the Equipment. Only the source's *name* is
     * kept — [SelfSteps.named], the half that denotes the card in any sentence — and the pronoun
     * declines until a card's golden says which object it should be. "that many" is the event's
     * damage exactly as on the source's own rows.
     */
    private val attachedDamageCascade =
        Cascade(SelfSteps.named, tag = " after attached damage", positionScoped = Tokens.damageClauses)

    val step: Phrase<CardScript> = sourceCascade.step

    /**
     * The same vocabulary for a spell's own effect line; [Grammar]'s spell line is the only caller.
     * See [spellCascade].
     */
    val spellStep: Phrase<CardScript> = spellCascade.step

    /**
     * The same vocabulary for a damage trigger whose subject is the attached creature;
     * [Triggers]' attached damage prefixes are the only callers. See [attachedDamageCascade].
     */
    val attachedDamageStep: Phrase<CardScript> = attachedDamageCascade.step

    /**
     * The same vocabulary for a trigger whose event names a filter, where "it" is the object that
     * matched rather than the source. [Triggers.filteredTriggerRule] is the only caller, which is
     * what keeps the third anaphor unreachable from every other position.
     */
    val triggeredStep: Phrase<CardScript> = triggeredCascade.step

    /**
     * The same vocabulary for a trigger whose event reports an **amount of damage**, where "that
     * many" is that amount. [Triggers]' damage prefixes are the only callers, which is what keeps
     * the quantity anaphor unreachable from every other position.
     */
    val damageStep: Phrase<CardScript> = damageCascade.step

    // ---------------------------------------------------------------------------------------
    // Model helpers — the `match` side, kept out of the rules so like rules read alike
    // ---------------------------------------------------------------------------------------

    /**
     * The fixed amount a counted verb reads back.
     *
     * It recovers only the *number*; nothing here checks the target or the rest of the script,
     * because [countedStep]'s equality against its own `script(n)` already does, exhaustively. A
     * dynamic amount ("equal to the number of…") has no numeral to print, so it declines here.
     */
    internal fun damageDealt(effect: Effect): Int? = (effect as? DealDamageEffect)?.amount?.fixed()

    /**
     * The same readers before the `Fixed` unwrap, for [countedStepPair] and [lifeByProperty] —
     * which need the whole amount because the numeral and the "equal to …" clause are two domains
     * of one value, not a number and something else.
     */
    internal fun damageDealtAmount(effect: Effect): DynamicAmount? = (effect as? DealDamageEffect)?.amount

    internal fun lifeGainedAmount(effect: Effect): DynamicAmount? = (effect as? GainLifeEffect)?.amount

    internal fun lifeLostAmount(effect: Effect): DynamicAmount? = (effect as? LoseLifeEffect)?.amount

    /**
     * The kind and the count an `AddCounters` effect carries, aimed at [target].
     *
     * The target is checked *here* rather than by the caller because it is what tells the three
     * counter sentences apart — the source's own ("put a +1/+1 counter on ~"), the spell's chosen
     * one ("…on target creature") and the one an earlier clause chose ("…on it"). All three build
     * the same effect with a different [EffectTarget], so a reader that ignored it would let each
     * rule print the others' sentence.
     */
    internal fun countersAdded(effect: Effect?, target: EffectTarget): Pair<CounterType, Int>? {
        val add = effect as? AddCountersEffect ?: return null
        if (add.target != target) return null
        return add.counterType to add.count
    }

    /**
     * [countersAdded]'s dynamic sibling: the kind and the [DynamicAmount] an `AddDynamicCounters`
     * effect carries, aimed at [target].
     *
     * Two readers rather than one returning a union, because the two SDK types are what partition
     * the sentence position — a numeral is `AddCountersEffect` and a clause is
     * `AddDynamicCountersEffect`, and a rule that could read either would be able to print one
     * model two ways. [Amounts.namesX] is the other half of that split.
     */
    internal fun dynamicCountersAdded(effect: Effect?, target: EffectTarget): Pair<CounterType, DynamicAmount>? {
        val add = effect as? AddDynamicCountersEffect ?: return null
        if (add.target != target) return null
        return add.counterType to add.amount
    }

    /** The two fixed bonuses a `ModifyStats` effect carries, or null for a dynamic one. */
    internal fun fixedModifiers(effect: Effect?): Pair<Int, Int>? {
        val stats = effect as? ModifyStatsEffect ?: return null
        val power = stats.powerModifier.fixed() ?: return null
        val toughness = stats.toughnessModifier.fixed() ?: return null
        return power to toughness
    }

    /**
     * The fixed base power and toughness a `SetBaseStats` effect sets, or null when it sets one
     * half only or a dynamic value.
     */
    internal fun fixedBaseStats(effect: Effect?): Pair<Int, Int>? {
        val stats = effect as? SetBaseStatsEffect ?: return null
        if (stats.reevaluateContinuously) return null
        val power = stats.power?.fixed() ?: return null
        val toughness = stats.toughness?.fixed() ?: return null
        return power to toughness
    }

    /**
     * The [Keyword] a grant effect names, or null when it names a synthesized marker instead.
     *
     * `GrantKeywordEffect` holds a `String`, which is wider than the enum: the SDK also uses the
     * field for markers like `PROTECTION_FROM_BLACK` that no constant names. Reading it back has to
     * find the constant rather than assume one.
     */
    internal fun grantedKeyword(effect: Effect?): Keyword? {
        val grant = effect as? com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect ?: return null
        return Keyword.entries.firstOrNull { it.name == grant.keyword }
    }

    /**
     * What a whole [Keywords.keywordRun] denotes: one grant per keyword, over one object.
     *
     * A list of one is the bare effect rather than a one-element `CompositeEffect`, because that is
     * what the hand-written cards hold and what the SDK's composite means — an ordering of several
     * effects, which one effect does not have.
     */
    internal fun grants(keywords: List<Keyword>, target: EffectTarget): Effect {
        val effects = keywords.map { Effects.GrantKeyword(it, target) }
        return effects.singleOrNull() ?: Effects.Composite(effects)
    }

    /** [grants]'s inverse: the keywords a grant — or a composite of nothing but grants — names. */
    internal fun grantedKeywords(effect: Effect?): List<Keyword>? =
        grantedKeywords((effect as? CompositeEffect)?.effects ?: listOfNotNull(effect))

    /** The same over a clause's tail, for the rules whose first effect is a pump. */
    internal fun grantedKeywords(effects: List<Effect>): List<Keyword>? {
        if (effects.isEmpty()) return null
        return effects.map { grantedKeyword(it) ?: return null }
    }

    /** The group a mass effect iterates, or null when the effect is not a plain battlefield sweep. */
    private fun iteratedGroup(effect: Effect?): GameObjectFilter? {
        val forEach = effect as? com.wingedsheep.sdk.scripting.effects.ForEachEffect ?: return null
        val space = forEach.space as? com.wingedsheep.sdk.scripting.effects.IterationSpace.Group ?: return null
        return space.filter.baseFilter
    }

    /**
     * The filter a [Effects.DestroyAll] pipeline sweeps, or null when [effect] is not one.
     *
     * The pipeline is a two-step composite rather than a single node, so the destructuring reads
     * both halves and the caller's reconstruct-and-compare does the rest.
     */
    private fun destroyedGroup(effect: Effect?): GameObjectFilter? {
        val steps = (effect as? CompositeEffect)?.effects ?: return null
        val gather = steps.firstOrNull() as? GatherCardsEffect ?: return null
        val source = gather.source as? CardSource.BattlefieldMatching ?: return null
        return source.filter
    }

    private fun iteratedBody(effect: Effect?): Effect? =
        (effect as? com.wingedsheep.sdk.scripting.effects.ForEachEffect)?.body

    /**
     * The body of an iteration over **players**, or null when [effect] is not one.
     *
     * The [iteratedGroup] of the player space: `ForEachPlayerEffect` is a factory that lowers to a
     * `ForEachEffect` over `IterationSpace.Players`, so there is no class to test with `as?` and the
     * space has to be destructured the same way a group's is.
     */
    private fun iteratedPlayers(effect: Effect?, players: Player = Player.Each): Effect? {
        val forEach = effect as? com.wingedsheep.sdk.scripting.effects.ForEachEffect ?: return null
        val space = forEach.space as? com.wingedsheep.sdk.scripting.effects.IterationSpace.Players ?: return null
        return if (space.players == players) forEach.body else null
    }

    internal fun DynamicAmount.fixed(): Int? = (this as? DynamicAmount.Fixed)?.amount

    /**
     * The number of cards a draw script draws, or null when the script is not a bare draw.
     *
     * It recovers only the *number*: who draws, and whether the requirement beside the effect
     * matches that subject, is [draw]'s own `script != scriptFor(cards)` comparison to make, which
     * checks the whole script rather than one field.
     */
    private fun drawCount(script: CardScript): Int? {
        val effect = script.spellEffect as? DrawCardsEffect ?: return null
        if (script.copy(spellEffect = null, targetRequirements = emptyList()) != CardScript.EMPTY) return null
        return (effect.count as? DynamicAmount.Fixed)?.amount
    }
}
