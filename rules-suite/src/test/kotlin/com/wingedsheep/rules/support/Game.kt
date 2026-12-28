package com.wingedsheep.rules.support

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.view.Visibility
import com.wingedsheep.mtg.sets.tokens.PredefinedTokens
import com.wingedsheep.rules.coverage.Vocabulary
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardEntry
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.DraftSetup
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.tooling.CardValidator import com.wingedsheep.sdk.tooling.LintSeverity

/** Something a spell or ability can point at: a [Seat] or an [Obj]. */
sealed interface Target {
    val id: EntityId
}

/** The game is played with the [index]th permanent with only static abilities turned face down or stripped of its abilities. */
class Without(val index: Int, val how: How) {
    enum class How(val words: String) { LOST("lost its abilities"), FACE_DOWN("is face down") }
}

/** Thrown when the engine rejects an action. [Game.illegal] asserts on it. */
class IllegalMove(message: String) : AssertionError(message)

/**
 * A game in the first player's main phase, with empty hands and boards and a library of blank lands.
 *
 * Tests read as play: seats control permanents, cast spells, attack and block. Every payment is exact: a spell is
 * cast with precisely the mana named, and the test fails if any of it is left over, so a wrong cost
 * can't pass. An unexpected decision fails the test where it appears instead of being answered for it.
 */
class Game(
    players: Int = 2,
    format: Format = Format.Standard,
    commander: CardDefinition? = null,
    companion: CardDefinition? = null,
    alsoExisting: List<CardDefinition> = emptyList(),
    /** Stops where players look at their opening hands and may still mulligan. */
    openingHands: Boolean = false,
    /** What the first player brings from a Conspiracy Draft. Its cards have to be among [alsoExisting]. */
    draft: DraftSetup = DraftSetup(),
    /** Takes the abilities of one permanent away: see [Without]. */
    private val without: Without? = null,
) {
    /** Permanents with nothing but static abilities, in the order they were put onto the battlefield. */
    internal val statics = mutableListOf<CardDefinition>()

    internal fun placed(permanent: EntityId, card: CardDefinition) {
        val script = card.script
        if ((script.staticAbilities.isEmpty() && script.replacementEffects.isEmpty()) || script.triggeredAbilities.isNotEmpty() || script.activatedAbilities.isNotEmpty()) return
        statics += card
        if (without?.index != statics.lastIndex) return
        when (without.how) {
            Without.How.FACE_DOWN -> driver.addComponent(permanent, FaceDownComponent)
            Without.How.LOST -> driver.replaceState(state.addFloatingEffect(Layer.ABILITY, SerializableModification.RemoveAllAbilities, setOf(permanent), Duration.Permanent, EffectContext(null, you.id)))
        }
    }

    val driver = GameTestDriver()
    val seats: List<Seat>

    val you get() = seats[0]
    val opponent get() = seats[1]
    val thirdPlayer get() = seats[2]

    init {
        Vocabulary.record(format)
        driver.registerCards(PredefinedTokens.allTokens + filler)
        (alsoExisting + listOfNotNull(companion)).forEach(::register)
        val leader = commander ?: format.commanderDamageThreshold?.let { anyCommander }
        leader?.let(::register)
        val library = List(LIBRARY_SIZE) { filler.name }
        val decks = List(players) { Deck(library) }.toMutableList()
        companion?.let { decks[0] = Deck(library, sideboard = listOf(CardEntry(it.name)), companion = it.name) }
        val teams = if (format.sharesTeamLife || format is Format.TeamVsTeam) (0 until players).chunked(2) else null
        seats = driver.initMultiplayer(
            decks, format = format, commanders = leader?.let { List(players) { _ -> it.name } }.orEmpty(), teams = teams,
            skipMulligans = !openingHands, draftSetups = listOf(draft),
        ).map { Seat(this, it) }
        if (!openingHands) {
            seats.forEach { seat -> seat.hand.forEach { it.putInto(Zone.LIBRARY) } }
            advanceTo(Step.PRECOMBAT_MAIN)
        }
    }

    val state: GameState get() = driver.state
    val decision: PendingDecision? get() = driver.pendingDecision
    val stackSize: Int get() = driver.stackSize
    val activePlayer: Seat get() = seat(state.activePlayerId!!)
    val step: Step get() = state.step
    val battlefield: List<Obj> get() = seats.flatMap { it.battlefield }

    fun seat(id: EntityId) = seats.first { it.id == id }
    fun obj(id: EntityId) = Obj(this, id)

    /** Makes [card] known to the game, and its vocabulary known to the coverage ledger. It has to be a card we'd ship. */
    fun register(card: CardDefinition) {
        val errors = CardValidator.validate(card).filter { it.severity == LintSeverity.ERROR }
        check(errors.isEmpty()) { "Invalid test card: ${errors.joinToString { it.message }}" }
        Vocabulary.record(card)
        driver.registerCard(card)
    }

    fun submit(action: GameAction) {
        Vocabulary.record(action)
        check(decision == null || action is SubmitDecision || decision is SelectManaSourcesDecision) { "Answer the pending decision first: $decision" }
        if (without != null) {
            driver.submit(action).error?.let { throw IllegalMove(it) }
            return
        }
        val offers = move(action)?.takeUnless { action is CastSpell && action.targets.any(::isHiddenCard) }
            ?.let { wanted -> driver.legalActions(action.playerId).filter { it.affordable && move(it.action) == wanted } }
        val automatic = withAutomaticPayment(action)
        val refused = automatic?.let { refusal(it) }
        val refusedFromLands = automatic?.let { tapping(it) }
        val cheat = cheating(action)
        val unpayable = offeredInVain(action, offers.orEmpty())
        val amount = wrongAmount(action, offers.orEmpty())
        val before = state
        val forgeries = forgeries(action)
        val claims = falseClaims(action)
        val result = driver.submit(action)
        result.error?.let {
            if (automatic == null || refused != null) checkNotOffered(action, offers.orEmpty(), it)
            throw IllegalMove("${action::class.simpleName}: $it")
        }
        if (offers != null) checkOffered(action, offers)
        val after = state
        if (after.turnNumber != before.turnNumber) leftOver(before, after)?.let { throw AssertionError("Still there on the next turn: $it") }
        driver.replaceState(before)
        val forged = forgeries.firstOrNull { (_, forgery) -> refusal(forgery) == null }
        val claimed = claims.filter { (_, claim) -> claim !is CastSpell || choices(claim) == choices(action as CastSpell) || offers.orEmpty().none { (it.action as? CastSpell)?.let(::choices) == choices(claim) } }
            .firstOrNull { (_, claim) -> driver.replaceState(before); driver.submit(claim).error == null && decision == null && state != after }
        driver.replaceState(before)
        val misjudged = misjudged(action)
        driver.replaceState(after)
        if (refused != null) throw AssertionError("Automatic payment fails where paying by hand works: $refused for $action")
        if (refusedFromLands != null) throw AssertionError("Tapping lands fails where paying by hand works: $refusedFromLands for $action")
        if (unpayable != null) throw AssertionError("The engine offers a payment it refuses: $unpayable instead for $action")
        if (forged != null) throw AssertionError("The engine accepts ${forged.first}: ${forged.second} for $action")
        if (claimed != null) throw AssertionError("The engine believes a false claim, ${claimed.first}: ${claimed.second} for $action")
        if (misjudged != null) throw AssertionError("$misjudged: $action")
        offeredForNothing()?.let { throw AssertionError("The engine offers a move it refuses: $it") }
        if (amount != null) throw AssertionError("The engine takes the wrong amount in payment, $amount, for $action")
        if (cheat != null) throw AssertionError("The engine lets a player pay with $cheat for $action")
    }

    /**
     * A move the engine offers with nothing left to choose, but then refuses. What a player still fills in
     * themselves (targets, attackers, what to pay with) is not judged, and neither is passing.
     */
    private fun offeredForNothing(): String? {
        if (decision != null || state.gameOver) return null
        return driver.legalActions(state.priorityPlayerId ?: return null).filter(::isComplete).firstNotNullOfOrNull { offer ->
            refusal(offer.action)?.let { "$it: ${offer.action}" }
        }
    }

    private fun isComplete(offer: LegalAction) = with(offer) {
        affordable && minX == 0 && action !is PassPriority && action !is DeclareAttackers && action !is DeclareBlockers &&
            !requiresTargets && targetRequirements.isNullOrEmpty() && additionalCostInfo == null && modalEnumeration == null &&
            !tapForPower && !hasTapForGeneric && !requiresForage && !hasConvoke && !hasDelve &&
            // Mana that costs a sacrifice is paid by hand.
            (manaCostString.isNullOrEmpty() || manaCostString == "{0}" || autoTapPreview != null)
    }

    /** Where the engine offers [action] but refuses it, or the other way round, once the situation is different. */
    private fun misjudged(action: GameAction): String? {
        val wanted = move(action)?.takeUnless { action is CastSpell && action.targets.any(::isHiddenCard) } ?: return null
        val before = state
        return situations(action).firstNotNullOfOrNull { (words, change) ->
            driver.replaceState(change(before))
            val offers = driver.legalActions(action.playerId).filter { it.affordable && move(it.action) == wanted }
            val refused = refusal(action)
            driver.replaceState(before)
            when {
                refused != null && offers.any { sameWay(it.action, action) && it.allowsTargetsOf(action) } -> "Offered $words, but refused ($refused)"
                refused == null && offers.isEmpty() -> "Accepted $words, but not offered"
                else -> null
            }
        }
    }

    /** Whether every target of [action] is among those this offer lists; one that lists none has them chosen later. */
    private fun LegalAction.allowsTargetsOf(action: GameAction): Boolean {
        val listed = targetsListed()
        return listed.isEmpty() || targetsOf(action).all { it.toEntityId() in listed }
    }

    private fun LegalAction.targetsListed() = validTargets.orEmpty() + targetRequirements.orEmpty().flatMap { it.validTargets }

    private fun targetsOf(action: GameAction) = when (action) {
        is CastSpell -> action.targets
        is ActivateAbility -> action.targets
        else -> emptyList()
    }

    /** Whether both cast the card the same way: for the same kind of cost, from the same face. */
    private fun sameWay(offered: GameAction, wanted: GameAction) = offered !is CastSpell || wanted !is CastSpell ||
        offered.copy(targets = wanted.targets, xValue = wanted.xValue, paymentStrategy = wanted.paymentStrategy, alternativePayment = wanted.alternativePayment, additionalCostPayment = wanted.additionalCostPayment, chosenModes = wanted.chosenModes) == wanted

    /** Why the engine refuses [action], leaving the game as it was. */
    private fun refusal(action: GameAction): String? {
        val before = state
        return driver.submit(action).error.also { driver.replaceState(before) }
    }

    /**
     * What the engine wrongly accepts in place of what [action] sacrifices, taps, exiles, ...: the same thing twice,
     * somebody else's, or the card being cast.
     */
    private fun cheating(action: GameAction): String? {
        val paid = payment(action) ?: return null
        if (refusal(action) != null) return null
        val before = state
        return payments.firstNotNullOfOrNull { paying ->
            val used = paying.list(paid)?.takeIf { it.isNotEmpty() } ?: return@firstNotNullOfOrNull null
            val twice = used + used.first()
            val once = List(used.size) { used.first() }.takeIf { used.size > 1 }
            val itself = (action as? CastSpell)?.let { used.drop(1) + it.cardId }?.takeIf { it != used }
            fun accepts(ids: List<EntityId>) = refusal(with(action, paying.replace(paid, ids))) == null
            val wrongKind = notOfferedToPay(action, used.first())
            when {
                wrongKind.any { pays(it, with(action, paying.replace(paid, used.drop(1) + it))) } -> "what the cost doesn't ask for"
                accepts(twice) -> "the same thing once too often"
                once != null && accepts(once) -> "the same thing every time"
                itself != null && accepts(itself) -> "the very card it is cast from"
                else -> "what an opponent has".takeIf { opponentsCopyOf(used.first(), action.playerId)?.let { pays(it, with(action, paying.replace(paid, used.drop(1) + it))) } == true }
            }.also { driver.replaceState(before) }
        }
    }

    /** What the player has in the same place as [paid], but isn't offered to pay the cost of [action] with. */
    private fun notOfferedToPay(action: GameAction, paid: EntityId): List<EntityId> {
        val offers = driver.legalActions(action.playerId).filter { move(it.action) == move(action) }.mapNotNull { it.additionalCostInfo }
        val offered = offers.flatMap { listOf(it) + it.alsoRequired }
            .flatMap { it.validSacrificeTargets + it.validTapTargets + it.validDiscardTargets + it.validBounceTargets + it.validExileTargets }
        if (paid !in offered) return emptyList()
        val place = zoneOf(paid) ?: return emptyList()
        return state.getZone(place).filter { it !in offered && (place.zoneType != Zone.BATTLEFIELD || state.projectedState.getController(it) == action.playerId) }
    }

    /** Whether [action] can be taken and something happens to [theirs]; the engine may also ignore it and pay another way. */
    private fun pays(theirs: EntityId, action: GameAction): Boolean {
        val before = state
        val accepted = driver.submit(action).error == null
        val after = state
        driver.replaceState(before)
        return accepted && after.getEntity(theirs) != before.getEntity(theirs)
    }

    /** Gives another player the same card in the same zone, if [player] has it. */
    private fun opponentsCopyOf(id: EntityId, player: EntityId): EntityId? {
        if (id !in state.getBattlefield() && zoneOf(id)?.ownerId != player) return null
        val name = driver.state.getEntity(id)?.get<CardComponent>()?.name ?: return null
        if (driver.cardRegistry.getCard(name) == null) return null
        val other = seats.first { it.id != player }.id
        return when (zoneOf(id)?.zoneType) {
            Zone.BATTLEFIELD -> driver.putPermanentOnBattlefield(other, name)
            Zone.GRAVEYARD -> driver.putCardInGraveyard(other, name)
            Zone.HAND -> driver.putCardInHand(other, name)
            Zone.EXILE -> driver.putCardInExile(other, name)
            else -> null
        }
    }

    /** Why the engine doesn't offer or refuses [action] when the mana it's paid with is still in lands. */
    private fun tapping(action: GameAction): String? {
        val before = state
        val seat = seat(action.playerId)
        val pool = seat.pool
        if (seat.floatingMana == 0 || pool != ManaPoolComponent(pool.white, pool.blue, pool.black, pool.red, pool.green, pool.colorless)) return null
        manaLands.forEach(driver::registerCard)
        driver.replaceState(state.updateEntity(seat.id) { it.with(ManaPoolComponent()) })
        listOf(pool.white, pool.blue, pool.black, pool.red, pool.green, pool.colorless).zip(manaLands).forEach { (count, land) -> repeat(count) { driver.putPermanentOnBattlefield(seat.id, land.name) } }
        val offered = move(action)?.let { wanted -> driver.legalActions(seat.id).any { it.affordable && move(it.action) == wanted } } != false
        val refused = driver.submit(action).error
        driver.replaceState(before)
        return refused ?: "not offered".takeUnless { offered }
    }

    /** A move the engine accepts has to be one it offers, with the same targets: that is all a player gets to choose from. */
    private fun checkOffered(action: GameAction, offers: List<LegalAction>) {
        if (offers.isEmpty()) throw AssertionError("The engine accepted a move it doesn't offer: $action")
        if (action is CastSpell && offers.none { way(it.action as CastSpell) == way(action) })
            throw AssertionError("The engine accepted a way to cast that it doesn't offer: $action")
        checkPaymentOffered(action, offers)
        val offered = offers.flatMap { it.targetsListed() }
        if (offered.isEmpty()) return // its targets are chosen later, with its modes
        targetsOf(action).map { it.toEntityId() }.filter { it !in offered }.let {
            if (it.isNotEmpty()) throw AssertionError("The engine accepted a target it doesn't offer: $it for $action")
        }
    }

    /** Which face of the card is cast, and for which cost. */
    private fun way(cast: CastSpell) = with(cast) { listOf(faceIndex, castFaceDown, stickerKicks, castPrototyped, castFused, useWithoutPayingManaCost, useAlternativeCost, alternativeCostType) }

    /** Everything a player chooses about a cast that the engine lists as an offer of its own. */
    private fun choices(cast: CastSpell) = way(cast) + with(cast) { listOf(cardId, giftRecipient, declaredCostSlot, useFlashSacrifice, useOtherFixedCost) }

    /** What a cost was paid with has to be what the offer lets a player pick for it. */
    private fun checkPaymentOffered(action: GameAction, offers: List<LegalAction>) {
        val paid = payment(action) ?: return
        val pickable = offers.mapNotNull { it.additionalCostInfo }.flatMap { listOf(it) + it.alsoRequired }
            .flatMap { it.validSacrificeTargets + it.validTapTargets + it.validDiscardTargets + it.validBounceTargets + it.validExileTargets }
        if (pickable.isEmpty()) return // asked for later
        payments.flatMap { it.list(paid).orEmpty() }.filter { it !in pickable }.let {
            if (it.isNotEmpty()) throw AssertionError("The engine accepted a payment it doesn't offer: $it for $action")
        }
    }

    /** What is offered to pay a cost with, but refused in place of what [action] pays. The price in mana may differ. */
    private fun offeredInVain(action: GameAction, offers: List<LegalAction>): String? {
        val paid = payment(action) ?: return null
        if (offers.size != 1 || refusal(action) != null) return null
        val lists = offers.mapNotNull { it.additionalCostInfo }.flatMap { listOf(it) + it.alsoRequired }
            .filter { it.exileMinTotalWeight == 0 } // several cards add up to that; one alone needn't
            .flatMap { listOf(it.validSacrificeTargets, it.validTapTargets, it.validDiscardTargets, it.validBounceTargets, it.validExileTargets) }
        return payments.firstNotNullOfOrNull { paying ->
            val used = paying.list(paid)?.singleOrNull() ?: return@firstNotNullOfOrNull null
            lists.filter { used in it }.flatten().distinct().minus(used).firstNotNullOfOrNull { other ->
                refusal(with(action, paying.replace(paid, listOf(other))))?.takeUnless { "mana" in it }?.let { "$other ($it)" }
            }
        }
    }

    /** An amount to pay that isn't the offered one, one too few or one too many, but accepted in place of what [action] pays. */
    private fun wrongAmount(action: GameAction, offers: List<LegalAction>): String? {
        val paid = payment(action) ?: return null
        // An ability activated several times at once is paid for each time.
        if (action is ActivateAbility && action.repeatCount > 1) return null
        if (offers.size != 1 || refusal(action) != null) return null
        val costs = offers.mapNotNull { it.additionalCostInfo }.flatMap { listOf(it) + it.alsoRequired }
            .filter { it.exileMinTotalWeight == 0 && !it.countIsX }
        // The engine receives one list per payment channel. Two mandatory picks (e.g. a
        // land and another card) draw from the same list and their counts add up.
        fun combined(pick: (AdditionalCostData) -> Pair<List<EntityId>, IntRange>): Pair<List<EntityId>, IntRange> {
            val parts = costs.map(pick).filter { it.first.isNotEmpty() }
            return parts.flatMap { it.first }.distinct() to
                (parts.sumOf { it.second.first }..parts.sumOf { it.second.last })
        }
        val amounts = listOf(
            combined { it.validSacrificeTargets to it.sacrificeCount..it.sacrificeCount },
            combined { it.validTapTargets to it.tapCount..it.tapCount },
            combined { it.validDiscardTargets to it.discardCount..(it.discardMaxCount ?: it.discardCount) },
            combined { it.validBounceTargets to it.bounceCount..it.bounceCount },
            combined { it.validExileTargets to it.exileMinCount..it.exileMaxCount },
        )
        return payments.firstNotNullOfOrNull { paying ->
            val used = paying.list(paid).orEmpty().ifEmpty { return@firstNotNullOfOrNull null }
            val (from, amount) = amounts.singleOrNull { (from, amount) -> amount.last > 0 && from.containsAll(used) } ?: return@firstNotNullOfOrNull null
            val fewer = used.take(maxOf(0, amount.first - 1)).takeIf { it.isNotEmpty() && used.size >= amount.first }
            val more = from.take(amount.last + 1).takeIf { it.size > amount.last }
            listOfNotNull(fewer, more).firstNotNullOfOrNull { wrong ->
                // The engine may also fill in the right amount itself, or leave out what is too much.
                val taken = from.count { pays(it, with(action, paying.replace(paid, wrong))) }
                "$taken instead of $amount".takeIf { taken > 0 && taken !in amount }
            }
        }
    }

    private fun with(action: GameAction, payment: AdditionalCostPayment) = when (action) {
        is CastSpell -> action.copy(additionalCostPayment = payment)
        is ActivateAbility -> action.copy(costPayment = payment)
        else -> action
    }

    private fun payment(action: GameAction): AdditionalCostPayment? = when (action) {
        is CastSpell -> action.additionalCostPayment
        is ActivateAbility -> action.costPayment
        else -> null
    }

    /**
     * A move the engine refuses must not be one it offers: not as it stands, nor with the target it was refused for.
     * One that still has something to choose can't be judged, nor can its price: that may depend on the target.
     */
    private fun checkNotOffered(action: GameAction, offers: List<LegalAction>, why: String) {
        if ("mana" in why || "Cannot pay" in why) return
        // Whatever else is chosen, a spell can't be cast at the wrong time, or while its condition isn't met.
        if ("only be cast" in why || "ondition" in why) offers.firstOrNull { it.action is CastSpell && sameWay(it.action, action) && it.allowsTargetsOf(action) }
            ?.let { throw AssertionError("The engine offers a way to cast that it refuses ($why): $it") }
        val targets = when (action) {
            is CastSpell -> action.targets.takeIf { action == CastSpell(action.playerId, action.cardId, action.targets, paymentStrategy = action.paymentStrategy) }
            is ActivateAbility -> action.targets.takeIf { action == ActivateAbility(action.playerId, action.sourceId, action.abilityId, action.targets, paymentStrategy = action.paymentStrategy) }
            is PlayLand, is CycleCard, is ForetellCard, is PlotCard -> emptyList()
            else -> null
        }
        if (targets == null || targets.size > 1) return
        val wrong = offers.filter { it.isPlain() && it.minTargets <= targets.size.coerceAtLeast(1) }.firstOrNull { offer ->
            val offered = offer.targetsListed()
            if (targets.isEmpty()) offered.isEmpty() else targets.single().toEntityId() in offered
        }
        if (wrong != null) throw AssertionError("The engine offers a move it refuses ($why): $wrong")
    }

    /** Whether nothing but its targets is left to choose. */
    private fun LegalAction.isPlain() = when (val it = action) {
        is CastSpell -> it == CastSpell(it.playerId, it.cardId)
        is ActivateAbility -> it == ActivateAbility(it.playerId, it.sourceId, it.abilityId)
        else -> true
    }

    /** [action] with its mana left to the engine, if it says how to pay. */
    private fun withAutomaticPayment(action: GameAction): GameAction? = when (action) {
        is CastSpell -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is ActivateAbility -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is CycleCard -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is TypecycleCard -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is PlotCard -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is ForetellCard -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is IgnoreStaticEffect -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is StopDelayedTrigger -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is PutCompanionIntoHand -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is SuspendCardFromHand -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is TurnFaceUp -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        is UnlockRoomDoor -> action.takeIf { it.paymentStrategy == PaymentStrategy.FromPool }?.copy(paymentStrategy = PaymentStrategy.AutoPay)
        else -> null
    }

    /** No real spell targets a card in a hand or library, so the engine offers none that does; some tests here do. */
    private fun isHiddenCard(target: ChosenTarget) = target is ChosenTarget.Card && target.zone in setOf(Zone.HAND, Zone.LIBRARY)

    /** What a player picks from the moves on offer to start [action], or null if it isn't picked from there. */
    private fun move(action: GameAction): List<Any?>? = when (action) {
        is CastSpell -> listOf("cast", action.cardId)
        is ActivateAbility -> listOf("activate", action.sourceId, action.abilityId)
        is PlayLand -> listOf("play", action.cardId, action.asBackFace)
        is CycleCard -> listOf("cycle", action.cardId)
        is TypecycleCard -> listOf("typecycle", action.cardId)
        is ForetellCard -> listOf("foretell", action.cardId)
        is PlotCard -> listOf("plot", action.cardId)
        is SuspendCardFromHand -> listOf("suspend", action.cardId)
        is PutCompanionIntoHand -> listOf("companion", action.cardId)
        is TurnFaceUp -> listOf("face up", action.sourceId)
        is UnlockRoomDoor -> listOf("unlock", action.roomId, action.faceId)
        is CrewVehicle -> listOf("crew", action.vehicleId)
        is SaddleMount -> listOf("saddle", action.mountId)
        else -> null
    }

    /** Checks that the engine allows what [move] attempts, and leaves the game as it was. */
    fun legal(move: () -> Unit) {
        val before = state
        move()
        driver.replaceState(before)
    }

    /** Asserts that the engine rejects what [move] attempts, and leaves the game as it was. */
    fun illegal(move: () -> Unit) {
        val before = state
        try {
            move()
        } catch (_: IllegalMove) {
            driver.replaceState(before)
            return
        }
        throw AssertionError("Expected the move to be illegal, but the engine accepted it")
    }

    // ── Priority and the turn ─────────────────────────────────────────────

    fun pass() = submit(PassPriority(state.priorityPlayerId!!))

    /** Resolves the stack until it is empty or somebody has a decision to make. */
    fun resolve() {
        repeat(MAX_PASSES) {
            if (decision != null || stackSize == 0) return
            pass()
        }
        error("The stack never emptied")
    }

    /** Resolves only the top object of the stack. */
    fun resolveTop() {
        val size = stackSize
        repeat(seats.size) { if (decision == null && stackSize == size) pass() }
    }

    fun givePriorityTo(seat: Seat) {
        repeat(seats.size) { if (state.priorityPlayerId != seat.id) pass() }
        check(state.priorityPlayerId == seat.id) { "Couldn't hand priority over in $step" }
    }

    /** Passes priority until [step] of [whose] turn (by default, whoever gets there first). */
    fun advanceTo(step: Step, whose: Seat? = null) {
        repeat(MAX_PASSES) {
            if (state.step == step && (whose == null || state.activePlayerId == whose.id)) return
            passOnce()
        }
        error("Never reached $step (now in ${state.step})")
    }

    fun advanceToNextTurn() {
        val current = state.turnNumber
        repeat(MAX_PASSES) {
            if (state.turnNumber != current && state.step == Step.PRECOMBAT_MAIN) return
            passOnce()
        }
        error("The turn never ended")
    }

    /** Passes once, declaring no attacks or blocks and accepting the default combat damage on the way. */
    private fun passOnce() {
        when (val pending = decision) {
            null -> {
                val before = state
                driver.autoSubmitCombatDeclarationIfNeeded()
                if (state === before) pass()
            }
            is CombatResolutionDecision -> driver.confirmCombatDamage()
            is SelectCardsDecision ->
                if (step == Step.CLEANUP) driver.autoResolveDecision() else error("Unanswered decision: $pending")
            else -> error("Unanswered decision: $pending")
        }
    }

    /** Plays on to the next turn after a rule is done, as long as nobody has anything to decide: see [leftOver]. */
    internal fun playOutTheTurn() {
        val current = state.turnNumber
        repeat(MAX_PASSES) {
            if (state.gameOver || state.turnNumber != current) return
            val undecided = decision != null && decision !is CombatResolutionDecision && !(decision is SelectCardsDecision && step == Step.CLEANUP)
            if (undecided || (decision == null && state.priorityPlayerId == null)) return
            try { passOnce() } catch (_: IllegalMove) { return } // somebody must attack, block or keep a hand first
        }
    }

    // ── Combat ────────────────────────────────────────────────────────────

    /** The active player attacks [defender] with [attackers]. */
    fun attack(vararg attackers: Obj, defender: Target = seats.first { it != activePlayer }) =
        attackEach(*attackers.map { it to defender }.toTypedArray())

    fun attackEach(vararg attacks: Pair<Obj, Target>, bands: List<Set<Obj>> = emptyList()) {
        advanceTo(Step.DECLARE_ATTACKERS)
        val declared = attacks.associate { (attacker, defender) -> attacker.id to defender.id }
        submit(DeclareAttackers(activePlayer.id, declared, bands.map { band -> band.map { it.id }.toSet() }))
    }

    /** Declares the whole block at once: `block(wall to dragon, bear to dragon)`. */
    fun block(vararg blocks: Pair<Obj, Obj>) {
        advanceTo(Step.DECLARE_BLOCKERS)
        val declared = blocks.groupBy({ it.first.id }, { it.second.id })
        val defender = blocks.firstOrNull()?.first?.controller ?: seats.first { it != activePlayer }
        givePriorityTo(defender)
        submit(DeclareBlockers(defender.id, declared))
    }

    /** Plays out combat, assigning damage by the engine's defaults unless [assign] already answered. */
    fun combatDamage() = advanceTo(Step.POSTCOMBAT_MAIN)

    /** Passes priority until somebody is asked something. */
    fun advanceToDecision() {
        repeat(MAX_PASSES) { if (decision == null) passOnce() else return }
    }

    /**
     * Runs combat up to the damage decision and assigns [damage] (source to recipient, amount). A source
     * named here deals nothing to the recipients left out; the others keep the engine's defaults.
     */
    fun assign(vararg damage: Pair<Pair<Obj, Target>, Int>) {
        repeat(MAX_PASSES) {
            if (decision is CombatResolutionDecision) {
                val sources = damage.map { (edge, _) -> edge.first.id }
                val unnamed = pending<CombatResolutionDecision>().edges.filter { it.sourceId in sources }
                    .associate { (it.sourceId to it.targetId) to 0 }
                val plan = unnamed + damage.associate { (edge, amount) -> (edge.first.id to edge.second.id) to amount }
                val result = driver.submitCombatDamage(plan)
                result.error?.let { throw IllegalMove("Damage assignment: $it") }
                return
            }
            check(step != Step.POSTCOMBAT_MAIN) { "Nobody had a combat damage choice" }
            passOnce()
        }
    }

    // ── Decisions ─────────────────────────────────────────────────────────

    inline fun <reified T : PendingDecision> pending(): T =
        decision as? T ?: throw AssertionError("Expected a ${T::class.simpleName}, but have $decision")

    fun answer(response: DecisionResponse) = submit(SubmitDecision(decision!!.playerId, response))

    fun yes() = answerYesNo(true)
    fun no() = answerYesNo(false)
    private fun answerYesNo(choice: Boolean) = answer(YesNoResponse(pending<YesNoDecision>().id, choice))

    /** Picks the [index]th option, where the labels say less than the position does. */
    fun chooseOption(index: Int) = answer(OptionChosenResponse(pending<ChooseOptionDecision>().id, index))

    fun chooseTargets(vararg targets: Target) =
        chooseTargetsEach(targets.toList())

    /** Answers a prompt for several "target ..."s at once, one list for each. */
    fun chooseTargetsEach(vararg targets: List<Target>) =
        answer(TargetsResponse(pending<ChooseTargetsDecision>().id, targets.withIndex().associate { (i, chosen) -> i to chosen.map { it.id } }))

    /** Selects cards or permanents, from whichever selection prompt is open. */
    fun choose(vararg chosen: Target) {
        val ids = chosen.map { it.id }
        when (val pending = decision) {
            is OrderObjectsDecision, is ReorderLibraryDecision -> answer(OrderedResponse(pending.id, ids))
            is ChooseTargetsDecision -> chooseTargets(*chosen)
            is SearchLibraryDecision -> answer(CardsSelectedResponse(pending.id, ids))
            else -> answer(CardsSelectedResponse(pending<SelectCardsDecision>().id, ids))
        }
    }

    fun chooseColor(color: Color) = answer(ColorChosenResponse(pending<ChooseColorDecision>().id, color))
    fun chooseColors(vararg colors: Color) =
        answer(ColorChosenResponse(pending<ChooseColorDecision>().id, colors.first(), colors = colors.toList()))
    fun chooseNumber(number: Int) = answer(NumberChosenResponse(pending<ChooseNumberDecision>().id, number))
    fun chooseMode(vararg modes: Int) = answer(ModesChosenResponse(pending<ChooseModeDecision>().id, modes.toList()))

    /** Picks the option whose label contains [label]. */
    fun chooseOption(label: String) {
        val pending = pending<ChooseOptionDecision>()
        val index = pending.options.indexOfFirst { it.equals(label, ignoreCase = true) }
            .takeIf { it >= 0 } ?: pending.options.indexOfFirst { it.contains(label, ignoreCase = true) }
        check(index >= 0) { "No option '$label' among ${pending.options.take(20)}" }
        answer(OptionChosenResponse(pending.id, index))
    }

    /** Answers "change one [from] word to [to]". */
    fun changeWord(from: String, to: String) {
        val pending = pending<ChooseReplacementDecision>()
        fun List<String>.at(word: String) = indexOfFirst { it.equals(word, ignoreCase = true) }.also { check(it >= 0) { "No '$word' in $this" } }
        answer(ReplacementChosenResponse(pending.id, pending.fromOptions.at(from), pending.toOptions.at(to)))
    }

    fun distribute(vararg amounts: Pair<Target, Int>) =
        answer(DistributionResponse(pending<DistributeDecision>().id, amounts.associate { it.first.id to it.second }))

    /** Answers a "pay this?" prompt by paying [cost], which the payer is given. */
    fun payMana(cost: String) {
        val pending = pending<SelectManaSourcesDecision>()
        seat(pending.playerId).addMana(cost)
        answer(ManaSourcesSelectedResponse(pending.id, autoPay = true))
    }

    /** Answers a "pay this?" prompt with mana the payer already has, [tapping] permanents to waterbend. */
    fun pay(tapping: List<Obj> = emptyList()) =
        answer(ManaSourcesSelectedResponse(pending<SelectManaSourcesDecision>().id, autoPay = tapping.isEmpty(), waterbendPermanents = tapping.map { it.id }.toSet()))

    /** Answers a "pay this?" prompt by tapping exactly [sources] for mana. */
    fun payWith(vararg sources: Obj) =
        answer(ManaSourcesSelectedResponse(pending<SelectManaSourcesDecision>().id, selectedSources = sources.map { it.id }))

    fun declineToPay() = answer(ManaSourcesSelectedResponse(pending<SelectManaSourcesDecision>().id, declined = true))

    // ── Shared by Seat and Obj ────────────────────────────────────────────

    internal fun chosenTarget(target: Target): ChosenTarget {
        if (state.getEntity(target.id)?.get<PlayerComponent>() != null) return ChosenTarget.Player(target.id)
        if (target.id in state.stack) return ChosenTarget.Spell(target.id)
        val key = zoneOf(target.id) ?: return ChosenTarget.Permanent(target.id)
        return if (key.zoneType == Zone.BATTLEFIELD) ChosenTarget.Permanent(target.id)
        else ChosenTarget.Card(target.id, key.ownerId, key.zoneType)
    }

    internal fun zoneOf(id: EntityId): ZoneKey? = state.zones.entries.firstOrNull { id in it.value }?.key

    companion object {
        /** A way to name what pays a cost: how to read it, and how to replace it. */
        private class Paying(val list: (AdditionalCostPayment) -> List<EntityId>?, val replace: AdditionalCostPayment.(List<EntityId>) -> AdditionalCostPayment)

        private val payments = listOf(
            Paying(AdditionalCostPayment::sacrificedPermanents) { copy(sacrificedPermanents = it) },
            Paying(AdditionalCostPayment::tappedPermanents) { copy(tappedPermanents = it) },
            Paying(AdditionalCostPayment::variableCostPermanents) { copy(variableCostPermanents = it) },
            Paying(AdditionalCostPayment::bouncedPermanents) { copy(bouncedPermanents = it) },
            Paying(AdditionalCostPayment::exiledCards) { copy(exiledCards = it) },
            Paying(AdditionalCostPayment::discardedCards) { copy(discardedCards = it) },
            Paying(AdditionalCostPayment::revealedCards) { copy(revealedCards = it) },
            Paying(AdditionalCostPayment::beheldCards) { copy(beheldCards = it) },
            Paying(AdditionalCostPayment::cardsPutOnLibrary) { copy(cardsPutOnLibrary = it) },
        )

        /** A land for each color in WUBRG order, and one for colorless mana. */
        private val manaLands = listOf("Plains", "Island", "Swamp", "Mountain", "Forest").map { land("Basic Land — $it", name = "Mana $it") } +
            land(name = "Mana Waste") { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(1) } }

        /** Every library is made of these: a land that does nothing, so no test depends on what is drawn. */
        val filler = land(name = "Blank Land")

        /** Leads a deck in the commander formats when the test doesn't care who does. */
        val anyCommander = creature(2, 2, type = "Legendary Creature — Bear", name = "Blank Commander")
        const val LIBRARY_SIZE = 40
        private const val MAX_PASSES = 200
    }
}

/** A player, and everything a player can do. */
class Seat(val game: Game, override val id: EntityId) : Target {
    private val driver get() = game.driver
    private val state get() = game.state

    // ── Setup ─────────────────────────────────────────────────────────────

    /** Puts [card] onto the battlefield, ready to act, without it "entering". */
    fun controls(card: CardDefinition, tapped: Boolean = false, summoningSick: Boolean = false): Obj {
        game.register(card)
        val id = if (card.isCreature) driver.putCreatureOnBattlefield(this.id, card.name)
        else driver.putPermanentOnBattlefield(this.id, card.name)
        if (!summoningSick) driver.removeSummoningSickness(id)
        card.startingLoyalty?.let { driver.addComponent(id, CountersComponent(mapOf(CounterType.LOYALTY to it))) }
        if (tapped) driver.tapPermanent(id)
        game.placed(id, card)
        return game.obj(id)
    }

    fun holds(card: CardDefinition): Obj = put(card, driver::putCardInHand)
    fun hasInGraveyard(card: CardDefinition): Obj = put(card, driver::putCardInGraveyard)
    fun hasInExile(card: CardDefinition): Obj = put(card, driver::putCardInExile)
    fun hasOnTopOfLibrary(card: CardDefinition): Obj = put(card, driver::putCardOnTopOfLibrary)

    private fun put(card: CardDefinition, into: (EntityId, String) -> EntityId): Obj {
        game.register(card)
        return game.obj(into(id, card.name))
    }

    fun addMana(cost: String, x: Int = 0) {
        for (symbol in ManaCost.parse(cost).symbols) when (symbol) {
            is ManaSymbol.Colored -> driver.giveMana(id, symbol.color)
            is ManaSymbol.Phyrexian -> driver.giveMana(id, symbol.color)
            is ManaSymbol.Generic -> driver.giveColorlessMana(id, symbol.amount)
            is ManaSymbol.Colorless -> driver.giveColorlessMana(id, 1)
            is ManaSymbol.X -> driver.giveColorlessMana(id, x)
            else -> error("Name the mana that pays for $symbol")
        }
    }

    // ── Reading ───────────────────────────────────────────────────────────

    var life: Int
        get() = state.lifeTotal(id)
        set(value) = driver.setLifeTotal(id, value)

    val hand get() = zone(Zone.HAND)
    val library get() = zone(Zone.LIBRARY)
    val graveyard get() = zone(Zone.GRAVEYARD)
    val exile get() = zone(Zone.EXILE)
    val battlefield get() = state.projectedState.getBattlefieldControlledBy(id).map(game::obj)
    val creatures get() = battlefield.filter { it.isCreature }
    val tokens get() = battlefield.filter { it.isToken }
    val hasLost get() = id !in state.activePlayers

    fun zone(zone: Zone): List<Obj> = state.getZone(id, zone).map(game::obj)
    fun counters(type: CounterType): Int = state.getEntity(id)?.get<CountersComponent>()?.getCount(type) ?: 0

    /** Whether this player may know which card [card] is. */
    fun sees(card: Obj): Boolean =
        Visibility(driver.cardRegistry, conditionEvaluator = driver.services.conditionEvaluator)
            .isCardIdentityVisibleTo(state, card.zone!!, card.id, id)

    val pool get() = state.getEntity(id)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
    val floatingMana get() = with(pool) { white + blue + black + red + green + colorless + restrictedMana.size }

    // ── Playing ───────────────────────────────────────────────────────────

    /** Puts [card] in hand and casts it. See the other overload. */
    fun casts(
        card: CardDefinition,
        vararg targets: Target,
        x: Int? = null,
        paying: String = card.manaCost.toString(),
        with: CastSpell.() -> CastSpell = { this },
    ): Obj = casts(holds(card), *targets, x = x, paying = paying, with = with)

    /**
     * Casts [card] from wherever it is, with exactly the mana [paying] names, and leaves it on the stack.
     * [with] fills in what the other parameters don't cover (an alternative cost, chosen modes, ...).
     */
    fun casts(
        card: Obj,
        vararg targets: Target,
        x: Int? = null,
        paying: String = card.printed.manaCost.toString(),
        with: CastSpell.() -> CastSpell = { this },
    ): Obj {
        game.givePriorityTo(this)
        val before = floatingMana
        addMana(paying, x ?: 0)
        val spell = CastSpell(
            id, card.id, targets.map(game::chosenTarget), x, PaymentStrategy.FromPool,
        ).with()
        game.submit(spell)
        spentExactly(before, paying)
        return card
    }

    /** Casts [card] and resolves the stack. */
    fun resolves(
        card: CardDefinition,
        vararg targets: Target,
        x: Int? = null,
        paying: String = card.manaCost.toString(),
        with: CastSpell.() -> CastSpell = { this },
    ): Obj = casts(card, *targets, x = x, paying = paying, with = with).also { game.resolve() }

    /** Casts [card] from wherever it is and lets everything on the stack resolve. */
    fun resolves(
        card: Obj,
        vararg targets: Target,
        x: Int? = null,
        paying: String = card.printed.manaCost.toString(),
        with: CastSpell.() -> CastSpell = { this },
    ): Obj = casts(card, *targets, x = x, paying = paying, with = with).also { game.resolve() }

    /** Activates the [index]th activated ability of [source] (printed ones first, then granted ones). */
    fun activates(
        source: Obj,
        vararg targets: Target,
        index: Int = 0,
        x: Int? = null,
        paying: String = "",
        with: ActivateAbility.() -> ActivateAbility = { this },
    ) {
        if (game.decision !is SelectManaSourcesDecision) game.givePriorityTo(this)
        val before = floatingMana
        addMana(paying, x ?: 0)
        val granted = driver.legalActions(id).map { it.action }.filterIsInstance<ActivateAbility>()
            .filter { it.sourceId == source.id }.map { it.abilityId }
        val abilities = (source.printedAbilities.map { it.id } + granted).distinct()
        val ability = abilities.getOrNull(index) ?: throw IllegalMove("${source.name} has no activated ability #$index")
        game.submit(
            ActivateAbility(
                id, source.id, ability, targets.map(game::chosenTarget), xValue = x,
                paymentStrategy = PaymentStrategy.FromPool,
            ).with()
        )
        if (paying.isNotEmpty()) spentExactly(before, paying)
    }

    /** Takes any other action, with exactly the mana [paying] names. */
    fun takes(paying: String = "", action: (EntityId) -> GameAction) {
        game.givePriorityTo(this)
        val before = floatingMana
        addMana(paying)
        game.submit(action(id))
        if (paying.isNotEmpty()) spentExactly(before, paying)
    }

    fun plays(land: Obj) = takes { PlayLand(it, land.id) }

    /** What the engine offers this player right now. */
    val legalActions get() = driver.legalActions(id).filter { it.affordable }.map { it.action }

    fun canCast(card: Obj) = legalActions.any { it is CastSpell && it.cardId == card.id }

    private fun spentExactly(before: Int, paid: String) {
        // Paying can pause for a decision; the cost is then settled later.
        if (game.decision == null && floatingMana > before) {
            throw IllegalMove("Cost less than $paid: ${floatingMana - before} mana left over")
        }
    }

    override fun equals(other: Any?) = other is Seat && other.id == id
    override fun hashCode() = id.hashCode()
    override fun toString() = "Player ${game.seats.indexOf(this) + 1}"
}

/** A card, token or spell. Characteristics are the projected ones: what the game sees, not what is printed. */
class Obj(val game: Game, override val id: EntityId) : Target {
    private val state get() = game.state
    private val projected get() = state.projectedState
    private val entity get() = state.getEntity(id)
    private val card get() = entity?.get<CardComponent>()

    val printed: CardDefinition get() = game.driver.cardRegistry.requireCard(card!!.cardDefinitionId)
    /** None for a token no card describes: its abilities are granted ones. */
    internal val printedAbilities get() = game.driver.cardRegistry.getCard(card!!.cardDefinitionId)?.activatedAbilities.orEmpty()
    val name get() = projected.getName(id) ?: card?.name
    val zone: Zone? get() = game.zoneOf(id)?.zoneType ?: Zone.STACK.takeIf { id in state.stack }
    val owner get() = game.seat(card!!.ownerId!!)
    val controller get() = projected.getController(id)?.let(game::seat)

    val power get() = projected.getPower(id)
    val toughness get() = projected.getToughness(id)
    val stats get() = power to toughness
    val colors get() = if (onBattlefield) projected.getColors(id) else card?.colors.orEmpty().map { it.name }.toSet()
    val types get() = projected.getTypes(id)
    val subtypes get() = projected.getSubtypes(id)
    val isCreature get() = projected.isCreature(id)
    val isTapped get() = entity?.has<TappedComponent>() == true
    val isToken get() = entity?.has<com.wingedsheep.engine.state.components.identity.TokenComponent>() == true
    val damage get() = entity?.get<DamageComponent>()?.amount ?: 0

    val onBattlefield get() = zone == Zone.BATTLEFIELD
    val inGraveyard get() = zone == Zone.GRAVEYARD

    infix fun has(keyword: Keyword) = projected.hasKeyword(id, keyword)
    fun counters(type: CounterType = CounterType.PLUS_ONE_PLUS_ONE) =
        entity?.get<CountersComponent>()?.getCount(type) ?: 0

    fun withCounters(type: CounterType, count: Int): Obj = apply {
        val present = entity?.get<CountersComponent>() ?: CountersComponent()
        game.driver.addComponent(id, present.withAdded(type, count))
    }

    internal fun putInto(zone: Zone) {
        val from = game.zoneOf(id)!!
        game.driver.replaceState(state.moveToZone(id, from, ZoneKey(from.ownerId, zone)))
    }

    override fun equals(other: Any?) = other is Obj && other.id == id
    override fun hashCode() = id.hashCode()
    override fun toString() = "$name [$zone]"
}
