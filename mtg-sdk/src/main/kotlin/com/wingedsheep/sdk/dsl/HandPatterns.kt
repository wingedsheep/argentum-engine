package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.PipelineBuilder.Companion.namedPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ChooseActionEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.ConniveEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.DrawUpToEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.FeasibilityCheck
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.ForEachPlayerEffect
import com.wingedsheep.sdk.scripting.effects.GainLifeEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.RepeatDynamicTimesEffect
import com.wingedsheep.sdk.scripting.effects.RevealHandEffect
import com.wingedsheep.sdk.scripting.effects.SelectTargetEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Effect patterns for hand manipulation: discard, draw, loot, wheel,
 * and hand-to-zone operations.
 */
object HandPatterns {

    // Fixed output collections of the patterns below, as typed handles — a card that reads what
    // a pattern put somewhere ("draw a card for each card discarded this way") uses these rather
    // than spelling the pattern's key.

    /** The cards [discardCards] / [discardAnyNumber] (default `storeAs`) discarded. */
    val discarded: CollectionSlot = CollectionSlot("discarded")

    /** The hand [discardHand] discarded. */
    val discardedHand: CollectionSlot = CollectionSlot("discardedHand")

    /** The card(s) [putFromHand] chose to put onto the battlefield. */
    val putFromHandCards: CollectionSlot = CollectionSlot("putting")

    private fun PipelineBuilder.hand(
        player: Player = Player.You,
        filter: GameObjectFilter = GameObjectFilter.Any,
        name: String = "hand"
    ) = gather(Zone.HAND, player, filter, name)

    private fun choosePrompt(count: Int, action: String) =
        "Choose ${if (count == 1) "a card" else "$count cards"} to $action"

    private fun PipelineBuilder.chooseDiscard(count: Int, name: String = discarded.key) =
        chooseExactly(count, hand(), prompt = choosePrompt(count, "discard"), name = name)

    fun eachOpponentDiscards(count: Int, controllerDrawsPerDiscard: Int = 0): Effect {
        if (controllerDrawsPerDiscard <= 0) return eachOpponentDiscards(DynamicAmount.Fixed(count))

        return namedPattern {
            val moved = collectFrom(Player.EachOpponent, name = "discarded_by_opponents") {
                moveTracked(
                    chooseDiscard(count), CardDestination.ToZone(Zone.GRAVEYARD),
                    moveType = MoveType.Discard, name = "discarded_this_opponent"
                )
            }
            val cards = DynamicAmount.DistinctEntitiesInCollections(listOf(moved.key))
            val draws = if (controllerDrawsPerDiscard == 1) cards else DynamicAmount.Multiply(cards, controllerDrawsPerDiscard)
            run(DrawCardsEffect(draws))
        }
    }

    /**
     * Each opponent discards [count] cards, a number read at resolution — "for each {B}{B} spent
     * to cast it, each opponent discards a card" (Bladecoil Serpent).
     */
    fun eachOpponentDiscards(count: DynamicAmount): Effect =
        ForEachPlayerEffect(Player.EachOpponent, namedPattern {
            discard(chooseExactly(count, hand(), name = discarded.key))
        }.effects)

    /**
     * "Each player discards N cards" — the symmetric twin of [eachOpponentDiscards], including the
     * spell's controller, with the rules' simultaneous hidden choice (CR 101.4 and 101.4a; Liliana
     * of the Veil's ruling): each player in **APNAP order** ([Player.ActivePlayerFirst]) chooses
     * cards from *their own* hand without anything moving, and then every chosen card is discarded
     * at once. [PipelineBuilder.collectFrom] gathers each player's choice (`Player.You` rebinds
     * to the iterated player) into one collection, and a single [MoveType.Discard] move puts each
     * card into its owner's graveyard — so no later chooser sees an earlier player's discard, and
     * discard triggers see one simultaneous event. Rankle's Prank's first mode.
     *
     * @param count how many cards each player discards.
     */
    fun eachPlayerDiscards(count: Int): Effect = namedPattern {
        discardTogether { chooseDiscard(count, name = "chosenToDiscard") }
    }

    /** Finish all private selections before a single discard. The result remains available to later steps. */
    private fun PipelineBuilder.discardTogether(choose: PipelineBuilder.() -> CollectionSlot): CollectionSlot {
        val cards = collectFrom(Player.ActivePlayerFirst, name = "discarded_by_each_player", block = choose)
        discard(cards)
        return cards
    }

    /**
     * "Each player puts a card from their hand on top of their library" — Sadistic Augermage's dies
     * trigger. A [ForEachPlayerEffect] in **APNAP order** (CR 101.4), gathering, choosing and
     * moving within each iteration, the card going to the top of the iterated player's own library: `Player.You` rebinds per iteration, so each player gathers *their own*
     * hand, chooses their own card, and it lands on top of *their own* library.
     *
     * [MoveType.Default], not [MoveType.Discard] — a card put on top of a library is not discarded,
     * so nothing here should feed a discard trigger or a madness cast.
     *
     * Unlike [eachPlayerDiscards], the iterations run one after another rather than choosing
     * face-down and moving simultaneously. It is visible only in that a later player picks knowing
     * an earlier player has already moved a card — the cards themselves are hidden either way.
     *
     * @param count how many cards each player puts on top of their library.
     */
    fun eachPlayerPutsCardsOnTopOfLibrary(count: Int = 1): Effect =
        ForEachPlayerEffect(Player.ActivePlayerFirst, namedPattern {
            val cards = chooseExactly(
                count, hand(), name = "toLibrary", prompt = choosePrompt(count, "put on top of your library")
            )
            toLibraryTop(cards, order = CardOrder.Preserve)
        }.effects)

    /**
     * "Each opponent exiles a card from their hand" — Mindleech Ghoul's exploit payoff. Mirrors
     * [eachOpponentDiscards]'s [ForEachPlayerEffect] shape: one iteration per opponent with
     * `Player.You` rebound to the iterated opponent, so each opponent gathers *their own* hand,
     * that opponent (the iteration's controller/chooser) picks the card, and it moves to *their*
     * exile. Unlike a targeted single-player exile, this hits every opponent and needs no target.
     *
     * @param count how many cards each opponent exiles (default 1).
     */
    fun eachOpponentExilesFromHand(count: Int = 1): Effect =
        ForEachPlayerEffect(Player.EachOpponent, exileFromHand(count, EffectTarget.Controller).effects)

    fun discardCards(
        count: Int,
        target: EffectTarget = EffectTarget.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
    ): CompositeEffect =
        discardCards(
            DynamicAmount.Fixed(count),
            target,
            prompt = "Choose $count card${if (count != 1) "s" else ""} to discard",
            filter = filter,
        )

    /**
     * Discard a [DynamicAmount] of cards (e.g. "discard X cards, where X is the number of colors
     * of mana spent to cast this spell" — SOS Converge's Arcane Omens). Same Gather → Select →
     * Move pipeline as the fixed-count overload; the count is resolved at the SelectFromCollection
     * step. When [filter] is set, only matching hand cards are gathered for discard (e.g. a
     * filtered ward-discard cost — Saruman of Many Colors).
     */
    fun discardCards(
        count: DynamicAmount,
        target: EffectTarget = EffectTarget.Controller,
        prompt: String = "Choose cards to discard",
        filter: GameObjectFilter = GameObjectFilter.Any,
    ): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        val cards = chooseExactly(
            count, hand(player, filter), effectTargetToChooser(target), prompt = prompt, name = discarded.key
        )
        discard(cards, player)
    }

    /**
     * "Discard any number of cards" — the controller chooses any subset of their hand (including
     * none) to discard. The selected cards are stored under [storeAs], so the count is readable
     * downstream as `DynamicAmount.VariableReference("${storeAs}_count")` — e.g. Miasma Demon's
     * "you may discard any number of cards. When you do, up to that many target creatures each get
     * -2/-2" wires this as the [com.wingedsheep.sdk.scripting.effects.ReflexiveTriggerEffect]
     * action and reads `discarded_count` as the reflexive targets' `dynamicMaxCount`.
     *
     * Same Gather → Select → Move pipeline as the fixed-count [discardCards], but with
     * [SelectionMode.ChooseAnyNumber] (no minimum). [filter] restricts which hand cards are
     * eligible to discard.
     */
    fun discardAnyNumber(
        target: EffectTarget = EffectTarget.Controller,
        filter: GameObjectFilter = GameObjectFilter.Any,
        storeAs: String = "discarded",
        prompt: String = "Choose any number of cards to discard",
    ): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        val cards = chooseAnyNumber(
            hand(player, filter, "${storeAs}_candidates"), effectTargetToChooser(target),
            prompt = prompt, name = storeAs
        )
        discard(cards, player)
    }

    /**
     * Discard [count] cards, or satisfy the instruction by discarding fewer cards if
     * the selection includes [requiredMatches] cards matching [unlessFilter].
     *
     * Models "discard two cards unless you discard a creature/basic land/artifact card"
     * as one card-selection decision instead of a prior modal choice.
     */
    fun discardCardsUnlessMatching(
        count: Int,
        unlessFilter: GameObjectFilter,
        target: EffectTarget = EffectTarget.Controller,
        reducedCount: Int = 1,
        requiredMatches: Int = 1,
        prompt: String = "Choose $count cards to discard, or $reducedCount ${unlessFilter.description} card${if (reducedCount != 1) "s" else ""}"
    ): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        val cards = chooseExactly(
            count, hand(player), effectTargetToChooser(target), name = discarded.key, prompt = prompt,
            restrictions = listOf(SelectionRestriction.ReducedMinimumIfMatches(
                reducedMinimum = reducedCount, filter = unlessFilter, requiredMatches = requiredMatches
            ))
        )
        discard(cards, player)
    }

    fun discardRandom(count: Int, target: EffectTarget = EffectTarget.Controller): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        discard(chooseRandom(count, hand(player), name = discarded.key), player)
    }

    /**
     * "Put up to [count] cards from your hand onto the battlefield" — Gather (hand, matching
     * [filter]) → Select up to [count] → Move to the battlefield. The `ChooseUpTo` selection models
     * the "you may" (Elvish Pioneer, Kaalia of the Vast, Spelunking).
     *
     * [anyNumber] swaps the selection for [SelectionMode.ChooseAnyNumber], i.e. the unbounded
     * "put **any number** of … cards from your hand onto the battlefield" wording (Redshift,
     * Rocketeer Chief's exhaust ability) — [count] is then ignored.
     *
     * With [entersAttacking], [attackDefender] says what each card attacks:
     * [EnteringAttackDefender.CONTROLLER_CHOOSES] for a bare "tapped and attacking" (CR 508.4,
     * Minion of the Mighty), the default for "attacking that player" (Kaalia of the Vast).
     */
    fun putFromHand(
        filter: GameObjectFilter = GameObjectFilter.Any,
        count: Int = 1,
        entersTapped: Boolean = false,
        entersAttacking: Boolean = false,
        anyNumber: Boolean = false,
        prompt: String? = null,
        attackDefender: EnteringAttackDefender = EnteringAttackDefender.JOIN_SOURCE
    ): CompositeEffect = namedPattern {
        val candidates = hand(filter = filter, name = "put_candidates")
        val cards = if (anyNumber) {
            chooseAnyNumber(candidates, name = putFromHandCards.key, prompt = prompt)
        } else {
            chooseUpTo(count, candidates, name = putFromHandCards.key, prompt = prompt)
        }
        val placement = when {
            entersAttacking -> ZonePlacement.TappedAndAttacking
            entersTapped -> ZonePlacement.Tapped
            else -> ZonePlacement.Default
        }
        move(cards, CardDestination.ToZone(Zone.BATTLEFIELD, placement = placement), attackDefender = attackDefender)
    }

    fun eachOpponentMayPutFromHand(filter: GameObjectFilter = GameObjectFilter.Any): ForEachEffect =
        ForEachPlayerEffect(
            Player.EachOpponent,
            putFromHand(filter, anyNumber = true, prompt = "Choose cards to put onto the battlefield").effects
        )

    fun wheelEffect(players: Player = Player.Each): ForEachEffect =
        ForEachPlayerEffect(players, namedPattern {
            val cards = hand(name = "wheelHand")
            move(cards, CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Shuffled))
            run(DrawCardsEffect(cards.count))
        }.effects)

    /** Flux. Count each player's own discards after the simultaneous move, including zero. */
    fun eachPlayerDiscardsDraws(controllerBonusDraw: Int = 0): CompositeEffect {
        val redraw = namedPattern("Each player discards any number of cards, then draws that many cards") {
            val discarded = discardTogether {
                chooseAnyNumber(hand(), name = "toDiscard", prompt = "Choose any number of cards to discard")
            }
            forEachPlayer(Player.ActivePlayerFirst) {
                val own = filter(discarded, GameObjectFilter.Any.ownedByYou(), name = "ownDiscards")
                run(DrawCardsEffect(own.count))
            }
        }
        return if (controllerBonusDraw > 0) redraw then DrawCardsEffect(controllerBonusDraw) else redraw
    }

    fun discardHand(target: EffectTarget = EffectTarget.Controller): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        discard(hand(player, name = discardedHand.key), player)
    }

    fun eachPlayerDrawsX(
        includeController: Boolean = true,
        includeOpponents: Boolean = true
    ): ForEachEffect {
        val players = when {
            includeController && includeOpponents -> Player.Each
            includeOpponents -> Player.EachOpponent
            else -> Player.You
        }
        return ForEachPlayerEffect(
            players = players,
            effects = listOf(DrawCardsEffect(DynamicAmount.XValue))
        )
    }

    fun eachPlayerMayDraw(maxCards: Int, lifePerCardNotDrawn: Int = 0): ForEachEffect {
        val effects = mutableListOf<Effect>()
        effects.add(
            DrawUpToEffect(
                maxCards = maxCards,
                target = EffectTarget.Controller,
                storeNotDrawnAs = if (lifePerCardNotDrawn > 0) "cardsNotDrawn" else null
            )
        )
        if (lifePerCardNotDrawn > 0) {
            effects.add(
                GainLifeEffect(
                    amount = DynamicAmount.Multiply(
                        DynamicAmount.VariableReference("cardsNotDrawn"),
                        lifePerCardNotDrawn
                    ),
                    target = EffectTarget.Controller
                )
            )
        }
        return ForEachPlayerEffect(
            players = Player.ActivePlayerFirst,
            effects = effects
        )
    }

    fun loot(draw: Int = 1, discard: Int = 1): CompositeEffect = CompositeEffect(
        listOf(
            DrawCardsEffect(draw, EffectTarget.Controller),
            discardCards(discard)
        )
    )

    /**
     * Fixed-ceiling [discardUpToThenDraw] — "discard up to [max] cards, then draw that many cards",
     * the wording Tersa Lightshatter, Sokka, Bold Boomeranger and Greasewrench Goblin all print
     * verbatim. Only the prompt differs from the [DynamicAmount] overload, which can name the number.
     */
    fun discardUpToThenDraw(
        max: Int,
        draw: DynamicAmount? = null,
        storeAs: String = "discarded",
        prompt: String = "Discard up to $max card${if (max != 1) "s" else ""}",
    ): CompositeEffect = discardUpToThenDraw(DynamicAmount.Fixed(max), draw, storeAs, prompt)

    /**
     * "Discard up to [max] cards, then draw that many cards" — loot run backwards.
     *
     * The bound matters twice: the selection is *up to* [max], so declining entirely is legal and
     * then nothing is drawn, and the number drawn is the number **actually** discarded rather than
     * [max] — read off the pipeline collection's `${storeAs}_count`, so a player holding one card
     * discards one and draws one. Same Gather → Select → Move spine as [discardAnyNumber], with the
     * ceiling applied at the select step.
     *
     * Both halves are [DynamicAmount]s. [max] takes a resolution-time ceiling ("discard up to X
     * cards" off a cast X, or a count of permanents). [draw] defaults to `null`, meaning the printed
     * "that many"; pass one to decouple the draw from the discard — a cost-shaped discard whose
     * payoff is a flat or separately-scaled draw ("discard up to two cards, then draw three").
     */
    fun discardUpToThenDraw(
        max: DynamicAmount,
        draw: DynamicAmount? = null,
        storeAs: String = "discarded",
        prompt: String = "Choose cards to discard",
    ): CompositeEffect = namedPattern {
        val cards = chooseUpTo(max, hand(name = "${storeAs}_candidates"), name = storeAs, prompt = prompt)
        discard(cards)
        run(DrawCardsEffect(draw ?: cards.count))
    }

    /**
     * Read the Runes-style "draw X, then for each card drawn discard a card unless
     * you sacrifice a permanent" pipeline. Loops X times via [RepeatDynamicTimesEffect]
     * (iteration count = the X paid for the spell); each iteration presents a
     * [ChooseActionEffect] whose feasibility checks auto-skip the sacrifice option
     * when no permanents are controlled and the discard option when the hand is
     * empty, with the choice itself auto-resolving when only one of the two is feasible.
     */
    fun readTheRunes(): CompositeEffect = CompositeEffect(
        listOf(
            DrawCardsEffect(DynamicAmount.XValue, EffectTarget.Controller),
            RepeatDynamicTimesEffect(
                amount = DynamicAmount.XValue,
                body = ChooseActionEffect(
                    choices = listOf(
                        EffectChoice(
                            label = "Sacrifice a permanent",
                            effect = namedPattern {
                                val permanents = gather(CardSource.ControlledPermanents(Player.You), name = "rtr_perms")
                                sacrifice(chooseExactly(
                                    1, permanents, name = "rtr_sacrificed",
                                    prompt = "Choose a permanent to sacrifice", useTargetingUI = true
                                ))
                            },
                            feasibilityCheck = FeasibilityCheck.ControlsPermanentMatching(GameObjectFilter.Permanent)
                        ),
                        EffectChoice(
                            label = "Discard a card",
                            effect = discardCards(1, EffectTarget.Controller),
                            feasibilityCheck = FeasibilityCheck.HasCardsInZone(Zone.HAND)
                        )
                    )
                )
            )
        ),
        descriptionOverride = "Draw X cards. For each card drawn this way, discard a card unless you sacrifice a permanent."
    )

    /** Draw first so the new cards are among the discard choices. */
    private fun PipelineBuilder.drawThenDiscard(
        count: DynamicAmount,
        prefix: String,
        prompt: String
    ): CollectionSlot {
        run(DrawCardsEffect(count))
        val hand = hand(name = "${prefix}_hand")
        val cards = chooseExactly(count, hand, name = "${prefix}_discarded", prompt = prompt)
        discard(cards)
        return cards
    }

    /** Single-card connive and recruit share the discard test, with different payoffs. */
    internal fun onNonlandDiscard(
        description: String,
        prefix: String,
        prompt: String,
        payoff: Effect
    ): CompositeEffect = namedPattern(description) {
        val cards = drawThenDiscard(DynamicAmount.Fixed(1), prefix, prompt)
        ifNotEmpty(cards, GameObjectFilter.Nonland) { run(payoff) }
    }

    private fun connivePipeline(onNonland: Effect): CompositeEffect =
        onNonlandDiscard("Connive", "connive", "Choose a card to discard", onNonland)

    /**
     * Connive (CR 701.50): draw a card, then discard a card. If the discarded card
     * is a nonland, put a +1/+1 counter on [target].
     *
     * The pipeline is wrapped in [ConniveEffect] so the keyword action has a name and a subject —
     * [target] is the conniving permanent (CR 701.50a puts the counter on it). That is what lets a
     * printed replacement reach it ("If a creature you control would connive, instead …", Leader,
     * Super-Genius) and what lets the connive emit its CR 701.50f event. The pipeline itself is
     * unchanged and still runs step for step; see [ConniveEffect].
     */
    fun connive(target: EffectTarget = EffectTarget.Self): Effect = ConniveEffect(
        subject = target,
        body = connivePipeline(
            AddCountersEffect(
                counterType = CounterType.PLUS_ONE_PLUS_ONE,
                count = 1,
                target = target
            )
        )
    )

    /**
     * Connive N (CR 701.50d): draw [count] cards, then discard that many, then put a +1/+1 counter
     * on [target] for each nonland card discarded this way — "target creature you control connives
     * X, where X is …" (Spymaster's Vault).
     *
     * N is evaluated once, before the draw, and stored as `connive_n`, so an amount the connive
     * itself changes (cards in hand) can't drift between the draw and the discard. A hand smaller
     * than N after the draw discards what it has. Wrapped in [ConniveEffect] with [count], so it is
     * replaced and observed like any connive — and a connive 0 does nothing at all (CR 701.50e).
     */
    fun connive(target: EffectTarget, count: DynamicAmount): Effect =
        if (count == DynamicAmount.Fixed(1)) connive(target)
        else ConniveEffect(
            subject = target,
            count = count,
            body = namedPattern("Connive ${count.description}") {
                val n = storeNumber(count, name = "connive_n")
                val cards = drawThenDiscard(n.amount, "connive", "Choose cards to discard")
                val nonlands = filter(cards, GameObjectFilter.Nonland, name = "connive_nonland")
                run(AddDynamicCountersEffect(
                    counterType = CounterType.PLUS_ONE_PLUS_ONE, amount = nonlands.count, target = target
                ))
            }
        )

    /**
     * Connive variant whose +1/+1 counter lands on a *chosen target* rather than the conniving
     * permanent itself — the "When you discard a nonland card this way, put a +1/+1 counter on
     * target creature you control" shape (Teo, Spirited Glider).
     *
     * Unlike [connive] (counter goes on a fixed [EffectTarget], default Self), the recipient is a
     * reflexive target: it is selected at resolution via [SelectTargetEffect] *inside* the nonland
     * gate, so the player only picks a creature once a nonland card has actually been discarded —
     * never up front, and never when the discard turns out to be a land (or the hand was empty). The
     * counter then lands on that [EffectTarget.PipelineTarget].
     *
     * Deliberately *not* wrapped in [ConniveEffect], unlike [connive]: Teo's printed text spells the
     * looting out ("draw a card, then discard a card…") and never uses the word connive, so it is
     * not the keyword action. Wrapping it would wrongly expose it to "if a creature you control
     * would connive" replacements and make it fire connive triggers.
     *
     * @param requirement what the chosen counter recipient must satisfy (e.g.
     *   `TargetObject(filter = TargetFilter.CreatureYouControl)`).
     */
    fun conniveTargeting(
        requirement: TargetRequirement,
        storeAs: String = "connive_counter_target",
    ): CompositeEffect = connivePipeline(
        CompositeEffect(
            listOf(
                SelectTargetEffect(requirement = requirement, storeAs = storeAs),
                AddCountersEffect(
                    counterType = CounterType.PLUS_ONE_PLUS_ONE,
                    count = 1,
                    target = EffectTarget.PipelineTarget(storeAs)
                )
            )
        )
    )

    /**
     * Rummage: "Discard a card. If you do, draw a card." — discard first, then draw
     * only as many cards as were actually discarded. When the hand is empty the
     * discard resolves to zero and no card is drawn.
     */
    fun rummage(count: Int = 1): CompositeEffect = namedPattern {
        val cards = chooseExactly(count, hand(), name = discarded.key, prompt = "Choose a card to discard")
        discard(cards)
        run(DrawCardsEffect(cards.count))
    }

    /**
     * "Target opponent reveals their hand. You choose a [filter] card from it. Exile that card."
     * — the Thoughtseize shape with exile instead of discard (Cruelclaw's Heist, Soul Search).
     *
     * The chooser is always the *controller*, not the revealing player: that asymmetry is what the
     * pattern is, so it is deliberately not derived from [target] the way [exileFromHand] derives
     * its chooser.
     *
     * @param storeChosenAs pipeline key holding the chosen card *before* the move.
     * @param storeExiledAs when non-null, pipeline key holding the cards that actually reached
     *   exile — the key to read for any rider that keys off the exiled card ("if the card's mana
     *   value is 1 or less …"), since it is empty when nothing was chosen or nothing moved.
     * @param revealHand `false` drops the leading [RevealHandEffect] and keeps only the
     *   choose-and-exile tail. For a card whose reveal is *unconditional* while the exile sits
     *   behind a "you may" or a mode (Cloak and Dagger, Entwined: "They reveal their hand. You
     *   **may** exile …"), the reveal has to be hoisted out of the optional half — bundling it in
     *   would make the reveal conditional too.
     * @param linkToSource `true` files the exiled card in the source permanent's linked-exile pile,
     *   which is what an "exile … until this leaves the battlefield" clause needs so its
     *   leaves-the-battlefield trigger can find the card again. `Effects.ExileUntilLeaves` only
     *   accepts battlefield permanents and graveyard cards, so it can't reach a hand — this flag is
     *   how a hand exile joins the same pile.
     */
    fun revealHandAndExileChosen(
        target: EffectTarget,
        filter: GameObjectFilter = GameObjectFilter.Nonland,
        prompt: String = "Choose a nonland card to exile",
        storeChosenAs: String = "chosenCard",
        storeExiledAs: String? = null,
        revealHand: Boolean = true,
        linkToSource: Boolean = false,
    ): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        if (revealHand) run(RevealHandEffect(target))
        val cards = chooseExactly(
            1, hand(player, filter, "${storeChosenAs}Candidates"), name = storeChosenAs, prompt = prompt
        )
        move(
            cards, CardDestination.ToZone(Zone.EXILE, player),
            storeMovedAs = storeExiledAs?.let(::CollectionSlot), linkToSource = linkToSource
        )
    }

    /**
     * Target player exiles cards from their hand.
     * "Target opponent exiles a card from their hand."
     */
    fun exileFromHand(count: Int = 1, target: EffectTarget): CompositeEffect = namedPattern {
        val player = effectTargetToPlayer(target)
        val cards = chooseExactly(
            count, hand(player), effectTargetToChooser(target), name = "exiled", prompt = choosePrompt(count, "exile")
        )
        exile(cards, player)
    }

}
