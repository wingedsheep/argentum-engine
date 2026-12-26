package com.wingedsheep.ai.engine

import com.wingedsheep.engine.mechanics.targeting.ControllerProtection
import com.wingedsheep.engine.mechanics.AbsorbInstances
import com.wingedsheep.engine.core.doesntUntapDuringUntapStep
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.targeting.ColorProtection
import com.wingedsheep.engine.mechanics.targeting.TypeQualityProtection
import com.wingedsheep.engine.mechanics.targeting.OpponentCardTypeProtection
import com.wingedsheep.engine.mechanics.targeting.SourceKindProtection
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.identity.functioningPrintedStatics
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.rules.BlockAsThough
import com.wingedsheep.engine.mechanics.combat.rules.LandwalkSuppression
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.engine.mechanics.combat.rules.BlockCheckContext
import com.wingedsheep.engine.mechanics.combat.rules.CantBeBlockedByCreaturesWithLessPowerRule
import com.wingedsheep.sdk.scripting.CantBeBlockedUnlessAllDefendersBlock
import com.wingedsheep.sdk.scripting.CantBlockCreaturesWithGreaterPower

/**
 * Pure utility functions for combat math used by CombatAdvisor.
 *
 * All functions are stateless — they read from GameState/ProjectedState
 * and return computed values without side effects.
 */
object CombatMath {

    // ── Evasion & Blocking Checks ───────────────────────────────────────

    /**
     * Returns true if [blocker] can legally block [attacker] based on evasion keywords.
     * This is a heuristic check covering the most common evasion abilities —
     * it doesn't replicate the full BlockEvasionRules pipeline.
     */
    fun canBeBlockedBy(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        blocker: EntityId,
        cardRegistry: CardRegistry? = null
    ): Boolean {
        val aKeywords = projected.getKeywords(attacker)
        val bKeywords = projected.getKeywords(blocker)

        // Unblockable
        if (AbilityFlag.CANT_BE_BLOCKED.name in aKeywords) return false

        // Flying: only blocked by flying or reach — or "as though it had reach" against this
        // attacker (Dragon Hunter), read by the same helper the engine's FlyingRule uses.
        if (Keyword.FLYING.name in aKeywords) {
            if (Keyword.FLYING.name !in bKeywords && Keyword.REACH.name !in bKeywords &&
                (cardRegistry == null ||
                    !BlockAsThough.blockerHas(state, blocker, attacker, Keyword.REACH, cardRegistry, PredicateEvaluator(cardRegistry)))
            ) return false
        }

        // Shadow (CR 702.28b): shadow and non-shadow creatures can't block one another — unless a
        // "can block creatures with shadow as though …" permission changes a side for this pair,
        // read by the same helper the engine's ShadowRule uses.
        if (Keyword.SHADOW.name in aKeywords) {
            if (cardRegistry == null) {
                if (Keyword.SHADOW.name !in bKeywords) return false
            } else {
                val evaluator = PredicateEvaluator(cardRegistry)
                if (BlockAsThough.attackerHas(state, attacker, blocker, Keyword.SHADOW, cardRegistry, evaluator) !=
                    BlockAsThough.blockerHas(state, blocker, attacker, Keyword.SHADOW, cardRegistry, evaluator)
                ) return false
            }
        } else if (Keyword.SHADOW.name in bKeywords) return false

        // Horsemanship: only blocked by horsemanship
        if (Keyword.HORSEMANSHIP.name in aKeywords) {
            if (Keyword.HORSEMANSHIP.name !in bKeywords) return false
        }

        // Skulk (CR 702.118b): can't be blocked by creatures with greater power
        if (Keyword.SKULK.name in aKeywords) {
            if ((projected.getPower(blocker) ?: 0) > (projected.getPower(attacker) ?: 0)) return false
        }

        // Fear: only blocked by artifact or black creatures
        if (Keyword.FEAR.name in aKeywords) {
            val bColors = projected.getColors(blocker)
            val bTypes = projected.getTypes(blocker)
            if ("BLACK" !in bColors && "ARTIFACT" !in bTypes) return false
        }

        // Intimidate: only blocked by artifact or same-color creatures
        if (Keyword.INTIMIDATE.name in aKeywords) {
            val aColors = projected.getColors(attacker)
            val bColors = projected.getColors(blocker)
            val bTypes = projected.getTypes(blocker)
            val sharesColor = aColors.any { it in bColors }
            if (!sharesColor && "ARTIFACT" !in bTypes) return false
        }

        // "Target creature can't block this creature this turn" (Screeching Griffin, Kozilek's
        // Pathfinder): a pairwise floating restriction, the engine's CantBlockSpecificAttackerRule.
        if (state.floatingEffects.any { floating ->
                val modification = floating.effect.modification
                modification is SerializableModification.CantBlockSpecificAttacker &&
                    modification.attackerId == attacker && blocker in floating.effect.affectedEntities
            }
        ) return false

        // Protection (CR 702.16f — attacking creatures with protection can't be blocked by creatures
        // that have the stated quality).
        if (isProtectedFromBlocker(state, projected, attacker, blocker)) return false

        // Menace: requires 2+ blockers (can't be single-blocked)
        // We return true here — menace is handled at the assignment level
        // since a single canBeBlockedBy check can't express "needs 2 blockers"

        // Ring-bearer evasion (CR 701.54c): a Ring-bearer can't be blocked by creatures with power
        // greater than the Ring-bearer's power, while still controlled by its designator. Driven by
        // RingBearerComponent rather than a card static, so it's invisible to the static-ability
        // checks below — mirror the engine's RingBearerCantBeBlockedByGreaterPowerRule here.
        val ringBearer = state.getEntity(attacker)
            ?.get<com.wingedsheep.engine.state.components.identity.RingBearerComponent>()
        if (ringBearer != null && projected.getController(attacker) == ringBearer.ownerId) {
            val bearerPower = projected.getPower(attacker) ?: 0
            val blockerPower = projected.getPower(blocker) ?: 0
            if (blockerPower > bearerPower) return false
        }

        // Landwalk checks (approximate — check if opponent controls matching land)
        val attackerController = projected.getController(attacker)
        val blockerController = projected.getController(blocker)
        if (blockerController != null) {
            val defenderLands = projected.getBattlefieldControlledBy(blockerController)
            // "Can be blocked as though it didn't have <X>walk" (Quagmire) — same reader as the
            // engine, consulted only once a landwalk would otherwise apply.
            val suppressed by lazy(LazyThreadSafetyMode.NONE) {
                if (cardRegistry == null) emptySet()
                else LandwalkSuppression.suppressedLandwalks(state, attacker, cardRegistry, PredicateEvaluator(cardRegistry))
            }
            fun walks(keyword: Keyword, land: String) =
                keyword.name in aKeywords && defenderLands.any { projected.hasSubtype(it, land) } && keyword !in suppressed
            if (walks(Keyword.SWAMPWALK, "Swamp")) return false
            if (walks(Keyword.FORESTWALK, "Forest")) return false
            if (walks(Keyword.ISLANDWALK, "Island")) return false
            if (walks(Keyword.MOUNTAINWALK, "Mountain")) return false
            if (walks(Keyword.PLAINSWALK, "Plains")) return false
            if (walks(Keyword.DESERTWALK, "Desert")) return false
            fun walksAny(keyword: Keyword, land: (EntityId) -> Boolean) =
                keyword.name in aKeywords && defenderLands.any { projected.hasType(it, "LAND") && land(it) } &&
                    keyword !in suppressed
            if (walksAny(Keyword.NONBASIC_LANDWALK) { !projected.hasType(it, "BASIC") }) return false
            if (walksAny(Keyword.LEGENDARY_LANDWALK) { projected.isLegendary(it) }) return false
        }

        // Attacker-side filter restrictions (e.g., "can't be blocked by creatures with power 2 or less")
        if (cardRegistry != null) {
            // "Creatures with power less than <source>'s power can't block it" (Howlgeist) and its
            // group form "... can't block creatures you control" (Champion of Lambholt): the engine's
            // own rule, so the threshold is the source's projected power and a lost-abilities or
            // face-down source restricts nothing.
            if (blockerController != null &&
                CantBeBlockedByCreaturesWithLessPowerRule(PredicateEvaluator(cardRegistry)).check(
                    BlockCheckContext(state, projected, attacker, blocker, blockerController, cardRegistry)
                ) != null
            ) return false
            // A face-down attacker has no printed text to read (and reading it would leak the
            // hidden card), and one that lost all abilities has none either.
            if (!projected.hasLostAllAbilities(attacker)) {
                val attackerDef = state.getEntity(attacker)?.faceUpCardDefinition(cardRegistry)
                if (attackerDef != null) {
                    val attackerController = projected.getController(attacker)
                    val predicateEvaluator = PredicateEvaluator(cardRegistry)
                    // "Can't be blocked unless all creatures defending player controls block it"
                    // (Tromokratis): only a lone creature can stop it on its own, and the AI never
                    // commits a whole board to one attacker — read it as unblockable otherwise.
                    if (blockerController != null && requiresAllDefendersToBlock(state, projected, attacker, cardRegistry) &&
                        projected.getBattlefieldControlledBy(blockerController).count { projected.isCreature(it) } > 1
                    ) return false
                    // As the attacker's text reads now (CR 612.1): the engine judges the block by the
                    // changed words, so the printed ones would plan blocks it rejects.
                    for (ability in state.functioningPrintedStatics(attacker, cardRegistry).filterIsInstance<CantBeBlockedBy>()) {
                        if (ability.filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self && attackerController != null) {
                            val ctx = PredicateContext(controllerId = attackerController, sourceId = attacker)
                            if (predicateEvaluator.matches(state, projected, blocker, ability.blockerFilter, ctx)) {
                                return false
                            }
                        }
                    }
                }
            }

            // Blocker-side restrictions (e.g., "can block only creatures with flying")
            val canOnlyBlockFilters = projected.getCanOnlyBlockCreaturesWithFilters(blocker)
            if (canOnlyBlockFilters.isNotEmpty()) {
                val blockerController = projected.getController(blocker)
                if (blockerController != null) {
                    val predicateEvaluator = PredicateEvaluator(cardRegistry)
                    val ctx = PredicateContext(controllerId = blockerController, sourceId = blocker)
                    for (filter in canOnlyBlockFilters) {
                        if (!predicateEvaluator.matches(state, projected, attacker, filter, ctx)) {
                            return false
                        }
                    }
                }
            }
            // Same read as the attacker side: no printed restriction while face down or ability-less.
            if (!projected.hasLostAllAbilities(blocker)) {
                val cardDef = state.getEntity(blocker)?.faceUpCardDefinition(cardRegistry)
                if (cardDef != null) {
                    for (ability in cardDef.staticAbilities) {
                        when (ability) {
                            is CantBlockCreaturesWithGreaterPower -> {
                                if (ability.filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self) {
                                    val aPower = projected.getPower(attacker) ?: 0
                                    val bPower2 = projected.getPower(blocker) ?: 0
                                    if (aPower > bPower2) return false
                                }
                            }
                            else -> {}
                        }
                    }
                }
            }
        }

        return true
    }

    /**
     * Whether [attacker]'s protection stops [blocker] from blocking it — the same qualities the
     * engine's `ProtectionFrom*Rule`s in `BlockEvasionRules` read, none of which need a card
     * registry, so they hold on every caller of [canBeBlockedBy] and not only the ones that pass one.
     *
     * Without this, every pro-colour creature looked blockable by a creature of that colour: the
     * crack-back estimate behind an attack plan counted black blockers against a pair of
     * pro-black Centaur tokens and sent the AI's only green creature in, one life short of
     * surviving the swing back.
     */
    private fun isProtectedFromBlocker(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        blocker: EntityId,
    ): Boolean {
        if (ColorProtection.isProtected(projected, attacker, projected.getColors(blocker))) return true
        if (TypeQualityProtection.matchedQuality(projected, attacker, blocker) != null) return true
        if (projected.getTypes(blocker).any { projected.hasKeyword(attacker, "PROTECTION_FROM_CARDTYPE_${it.uppercase()}") }) return true
        if (OpponentCardTypeProtection.matchedType(
                state, projected, attacker, projected.getTypes(blocker), projected.getController(blocker)
            ) != null
        ) return true
        if (ControllerProtection.matchedQuality(state, projected, attacker, projected.getController(blocker)) != null) return true
        return SourceKindProtection.isProtectedFromObject(state, attacker, blocker)
    }

    /**
     * Returns all [opponentBlockers] that can legally block [attacker].
     */
    fun getValidBlockersFor(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        opponentBlockers: List<EntityId>,
        cardRegistry: CardRegistry? = null,
    ): List<EntityId> {
        return opponentBlockers.filter { canBeBlockedBy(state, projected, attacker, it, cardRegistry) }
    }

    /**
     * Whether [attacker] "can't be blocked unless all creatures defending player controls block it"
     * (Tromokratis) — its own printed copy or one granted to it, while it keeps its abilities.
     */
    fun requiresAllDefendersToBlock(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        cardRegistry: CardRegistry,
    ): Boolean {
        fun CantBeBlockedUnlessAllDefendersBlock.onSelf() =
            filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self
        return (state.functioningPrintedStatics(attacker, cardRegistry) + projected.liveStaticGrantsOn(attacker))
            .any { it is CantBeBlockedUnlessAllDefendersBlock && it.onSelf() }
    }

    /**
     * Returns true if [attacker] cannot be blocked by any creature in [opponentBlockers].
     */
    fun isEvasive(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        opponentBlockers: List<EntityId>,
        cardRegistry: CardRegistry? = null,
    ): Boolean {
        // Menace creatures need 2+ blockers, treat as evasive if opponent has ≤1 valid blocker
        val aKeywords = projected.getKeywords(attacker)
        val validBlockers = getValidBlockersFor(state, projected, attacker, opponentBlockers, cardRegistry)
        if (Keyword.MENACE.name in aKeywords) return validBlockers.size <= 1
        return validBlockers.isEmpty()
    }

    // ── Combat Outcome Calculations ─────────────────────────────────────

    /**
     * Returns how much damage [attacker] would deal to the defending player
     * if blocked by [blocker]. Accounts for trample; returns 0 if no trample.
     */
    fun damageDealtThrough(
        projected: ProjectedState,
        attacker: EntityId,
        blocker: EntityId
    ): Int {
        val aPower = projected.getPower(attacker) ?: 0
        val aKeywords = projected.getKeywords(attacker)
        val bToughness = projected.getToughness(blocker) ?: 0

        if (Keyword.TRAMPLE.name !in aKeywords) return 0

        // With deathtouch + trample, only 1 damage needed per blocker
        val lethalDamage = if (Keyword.DEATHTOUCH.name in aKeywords) 1 else bToughness
        return (aPower - lethalDamage).coerceAtLeast(0)
    }

    /**
     * Returns how much damage is prevented by blocking [attacker] with [blocker].
     * For tramplers, this is only the blocker's toughness (or 1 with deathtouch).
     * For non-tramplers, this prevents all damage.
     */
    fun damagePreventedByBlock(
        projected: ProjectedState,
        attacker: EntityId,
        blocker: EntityId
    ): Int {
        val aPower = projected.getPower(attacker) ?: 0
        val aKeywords = projected.getKeywords(attacker)

        if (Keyword.TRAMPLE.name !in aKeywords) return aPower

        // With trample, only prevent damage equal to blocker toughness
        val bToughness = projected.getToughness(blocker) ?: 0
        // With deathtouch + trample, attacker only needs to assign 1 to blocker
        val lethalForBlocker = if (Keyword.DEATHTOUCH.name in aKeywords) 1 else bToughness
        return lethalForBlocker.coerceAtMost(aPower)
    }

    /** What one hit from [source] deals to the creature [target]: its power, less what the target absorbs. */
    fun hitOn(state: GameState, projected: ProjectedState, source: EntityId, target: EntityId): Int =
        ((projected.getPower(source) ?: 0) - AbsorbInstances.total(state, projected, target)).coerceAtLeast(0)

    /**
     * Would [attacker] kill [defender] in regular combat?
     * Accounts for power, toughness, existing damage, deathtouch, absorb, and indestructible.
     */
    fun wouldKillInCombat(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        defender: EntityId
    ): Boolean {
        val aKeywords = projected.getKeywords(attacker)
        val dKeywords = projected.getKeywords(defender)

        if (Keyword.INDESTRUCTIBLE.name in dKeywords) return false
        val aDeals = hitOn(state, projected, attacker, defender)
        if (aDeals <= 0) return false
        if (Keyword.DEATHTOUCH.name in aKeywords) return true

        val dToughness = projected.getToughness(defender) ?: 0
        val existingDamage = state.getEntity(defender)?.get<DamageComponent>()?.amount ?: 0
        return aDeals + existingDamage >= dToughness
    }

    /**
     * Who dies when [attacker] and [blocker] fight one-on-one: `(attacker dies, blocker dies)`.
     *
     * Plays the combat damage steps out (CR 510, 702.4, 702.7): a first-strike step in which first
     * and double strikers deal damage, then a regular step in which every creature still alive
     * without first strike deals it. So a double striker hits twice, a first striker that kills
     * takes nothing back — deathtouch included — and marked damage counts. Indestructible survives.
     * Absorb takes its N off each hit. Board-only: no tricks, triggers or other damage prevention.
     */
    fun duel(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        blocker: EntityId,
    ): Pair<Boolean, Boolean> {
        val aKeywords = projected.getKeywords(attacker)
        val bKeywords = projected.getKeywords(blocker)
        val aPower = hitOn(state, projected, attacker, blocker)
        val bPower = hitOn(state, projected, blocker, attacker)
        val aLeft = (projected.getToughness(attacker) ?: 0) - (state.getEntity(attacker)?.get<DamageComponent>()?.amount ?: 0)
        val bLeft = (projected.getToughness(blocker) ?: 0) - (state.getEntity(blocker)?.get<DamageComponent>()?.amount ?: 0)
        val aIndestructible = Keyword.INDESTRUCTIBLE.name in aKeywords
        val bIndestructible = Keyword.INDESTRUCTIBLE.name in bKeywords
        val aDeathtouch = Keyword.DEATHTOUCH.name in aKeywords
        val bDeathtouch = Keyword.DEATHTOUCH.name in bKeywords
        val aDouble = Keyword.DOUBLE_STRIKE.name in aKeywords
        val bDouble = Keyword.DOUBLE_STRIKE.name in bKeywords
        val aFirst = aDouble || Keyword.FIRST_STRIKE.name in aKeywords
        val bFirst = bDouble || Keyword.FIRST_STRIKE.name in bKeywords

        var toAttacker = 0
        var toBlocker = 0
        var aDead = false
        var bDead = false
        fun step(aDeals: Boolean, bDeals: Boolean) {
            val aHit = aDeals && !aDead && aPower > 0
            val bHit = bDeals && !bDead && bPower > 0
            if (aHit) toBlocker += if (aDeathtouch) maxOf(aPower, bLeft) else aPower
            if (bHit) toAttacker += if (bDeathtouch) maxOf(bPower, aLeft) else bPower
            aDead = !aIndestructible && toAttacker >= aLeft
            bDead = !bIndestructible && toBlocker >= bLeft
        }
        if (aFirst || bFirst) step(aFirst, bFirst)
        step(!aFirst || aDouble, !bFirst || bDouble)
        return aDead to bDead
    }

    /**
     * Does [blocker] survive being blocked by / blocking [attacker]?
     * Checks if the attacker's power is enough to kill the blocker.
     */
    fun survivesBlock(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        blocker: EntityId
    ): Boolean {
        return !wouldKillInCombat(state, projected, attacker, blocker)
    }

    /**
     * Does [blocker] survive first-strike damage from [attacker]?
     * If the attacker doesn't have first/double strike, the blocker always survives first-strike.
     * If the attacker has first strike and would kill the blocker, the blocker dies before dealing damage.
     */
    fun survivesFirstStrike(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        blocker: EntityId
    ): Boolean {
        val aKeywords = projected.getKeywords(attacker)
        val bKeywords = projected.getKeywords(blocker)

        val attackerHasFirstStrike = Keyword.FIRST_STRIKE.name in aKeywords || Keyword.DOUBLE_STRIKE.name in aKeywords
        if (!attackerHasFirstStrike) return true

        // If blocker also has first/double strike, damage is simultaneous
        val blockerHasFirstStrike = Keyword.FIRST_STRIKE.name in bKeywords || Keyword.DOUBLE_STRIKE.name in bKeywords
        if (blockerHasFirstStrike) return true

        // Attacker deals first-strike damage first — does it kill the blocker?
        return !wouldKillInCombat(state, projected, attacker, blocker)
    }

    /**
     * Can [blocker] actually deal damage to [attacker] in combat?
     * Returns false if the blocker dies to first strike before dealing damage.
     */
    fun blockerDealsDamage(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        blocker: EntityId
    ): Boolean {
        return survivesFirstStrike(state, projected, attacker, blocker)
    }

    /**
     * Effective incoming damage from [attacker], accounting for lifelink.
     * Lifelink damage is worth double: you lose life AND opponent gains life.
     */
    fun effectiveDamage(projected: ProjectedState, attacker: EntityId): Int {
        val power = projected.getPower(attacker) ?: 0
        val keywords = projected.getKeywords(attacker)
        return if (Keyword.LIFELINK.name in keywords) power * 2 else power
    }

    /**
     * Effective damage prevented by blocking [attacker] with [blocker], accounting for lifelink.
     */
    fun effectiveDamagePrevented(projected: ProjectedState, attacker: EntityId, blocker: EntityId): Int {
        val prevented = damagePreventedByBlock(projected, attacker, blocker)
        val keywords = projected.getKeywords(attacker)
        return if (Keyword.LIFELINK.name in keywords) prevented * 2 else prevented
    }

    // ── Lethal Analysis ─────────────────────────────────────────────────

    /**
     * Calculate guaranteed evasive damage — power from creatures that cannot be blocked.
     */
    fun calculateEvasiveDamage(
        state: GameState,
        projected: ProjectedState,
        attackers: List<EntityId>,
        opponentBlockers: List<EntityId>,
        cardRegistry: CardRegistry? = null,
    ): Int {
        return attackers
            .filter { isEvasive(state, projected, it, opponentBlockers, cardRegistry) }
            .sumOf { (projected.getPower(it) ?: 0).coerceAtLeast(0) }
    }

    /**
     * Simulate optimal blocking by the opponent and return how much damage gets through.
     * Uses a greedy assignment: opponent blocks the highest-power non-evasive attackers first
     * using their highest-toughness blockers (to prevent trample overflow).
     */
    fun calculateDamageThroughOptimalBlocking(
        state: GameState,
        projected: ProjectedState,
        attackers: List<EntityId>,
        opponentBlockers: List<EntityId>,
        /**
         * Whether a blocker may stand in front of an attacker it neither survives nor kills. True is
         * the worst case for the attacking side — every body soaks a hit — and is what "can we
         * survive at all" needs. False is what a defender actually does at a healthy life total:
         * it takes the hit rather than throw a creature away.
         */
        chumpBlocks: Boolean = true,
        /**
         * Let the blockers left over once every attacker has its blocker gang up on the tramplers,
         * each soaking its toughness more of the overflow. Without it a trampler meets one blocker
         * however many stand idle: a 7/7 trampler against five untapped creatures read as four
         * damage through — "lethal" at 3 life whatever the AI did, so the crack-back stopped
         * telling a chip attack from staying home (game `39e8aac6` turn 29).
         */
        stackOnTramplers: Boolean = false,
        /** Reads the blocking statics only the registry knows (Dragon Hunter's reach permission). */
        cardRegistry: CardRegistry? = null,
    ): Int {
        var totalDamage = 0
        val usedBlockers = mutableSetOf<EntityId>()
        val trampleBlocks = mutableMapOf<EntityId, MutableList<EntityId>>()

        // Separate evasive from blockable
        val evasive = mutableListOf<EntityId>()
        val blockable = mutableListOf<EntityId>()

        for (attacker in attackers) {
            if (isEvasive(state, projected, attacker, opponentBlockers, cardRegistry)) {
                evasive.add(attacker)
            } else {
                blockable.add(attacker)
            }
        }

        // Evasive damage goes through unimpeded
        totalDamage += evasive.sumOf { (projected.getPower(it) ?: 0).coerceAtLeast(0) }

        // For blockable attackers: opponent assigns blockers optimally to minimize damage
        // Sort blockable attackers by power descending (opponent blocks biggest threats first)
        val sortedBlockable = blockable.sortedByDescending { projected.getPower(it) ?: 0 }

        for (attacker in sortedBlockable) {
            val aPower = projected.getPower(attacker) ?: 0
            if (aPower <= 0) continue

            val aKeywords = projected.getKeywords(attacker)
            val hasTrample = Keyword.TRAMPLE.name in aKeywords

            // Find best blocker: for tramplers, use highest-toughness blocker to absorb most damage
            // For non-tramplers, any valid blocker prevents all damage — use cheapest
            val validBlockers = getValidBlockersFor(state, projected, attacker, opponentBlockers, cardRegistry)
                .filter { it !in usedBlockers }
                .filter { chumpBlocks || isWorthwhileBlock(state, projected, attacker, it) }

            // Handle menace: needs 2 valid blockers
            if (Keyword.MENACE.name in aKeywords && validBlockers.size <= 1) {
                totalDamage += aPower
                continue
            }

            if (validBlockers.isEmpty()) {
                totalDamage += aPower
                continue
            }

            // Menace takes two bodies to stop. Spending one let a single creature "block" a menace
            // attacker here, which read a board that needs three chumps to survive as one needing
            // two — and the crack-back it fed reported a lethal attack as no damage at all.
            val needed = if (Keyword.MENACE.name in aKeywords) 2 else 1
            if (hasTrample) {
                // Opponent picks the highest-toughness blockers to minimize overflow
                val bestBlockers = validBlockers.sortedByDescending { projected.getToughness(it) ?: 0 }.take(needed)
                trampleBlocks[attacker] = bestBlockers.toMutableList()
                usedBlockers.addAll(bestBlockers)
            } else {
                // Non-trampler: any blocker prevents all damage; opponent uses cheapest
                usedBlockers.addAll(validBlockers.sortedBy { creatureValue(state, projected, it) }.take(needed))
                // No damage gets through
            }
        }

        if (stackOnTramplers) {
            // Each idle body, biggest first, joins the trampler it can block that is still
            // spilling the most over its blockers.
            val idle = opponentBlockers.filter { it !in usedBlockers }
                .sortedByDescending { projected.getToughness(it) ?: 0 }
            for (blocker in idle) {
                val target = trampleBlocks.entries
                    .filter { (attacker, blockers) ->
                        trampleSpill(projected, attacker, blockers) > 0 &&
                            blocker in getValidBlockersFor(state, projected, attacker, listOf(blocker), cardRegistry) &&
                            (chumpBlocks || isWorthwhileBlock(state, projected, attacker, blocker))
                    }
                    .maxByOrNull { (attacker, blockers) -> trampleSpill(projected, attacker, blockers) }
                    ?: continue
                target.value += blocker
            }
        }
        totalDamage += trampleBlocks.entries.sumOf { (attacker, blockers) -> trampleSpill(projected, attacker, blockers) }

        return totalDamage
    }

    /** [blocker] survives [attacker], or lives long enough to kill it — a block, not a chump. */
    private fun isWorthwhileBlock(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        blocker: EntityId,
    ): Boolean =
        survivesBlock(state, projected, attacker, blocker) ||
            (survivesFirstStrike(state, projected, attacker, blocker) &&
                wouldKillInCombat(state, projected, blocker, attacker))

    /** How many times [creature] deals combat damage in one combat: twice with double strike. */
    fun combatHits(projected: ProjectedState, creature: EntityId): Int =
        if (projected.hasKeyword(creature, Keyword.DOUBLE_STRIKE)) 2 else 1

    /** All the combat damage [creature] deals in one combat. */
    fun damageOverCombat(projected: ProjectedState, creature: EntityId): Int =
        combatHits(projected, creature) * (projected.getPower(creature) ?: 0).coerceAtLeast(0)

    /** What [attacker] must assign to [blocker] before its trample damage moves on. */
    fun lethalShare(projected: ProjectedState, attacker: EntityId, blocker: EntityId): Int =
        if (projected.hasKeyword(attacker, Keyword.DEATHTOUCH)) 1 else projected.getToughness(blocker) ?: 0

    /** What a trampler still deals to the player through [blockers] in [hits] hits, each soaking its lethal share once. */
    fun trampleSpill(projected: ProjectedState, attacker: EntityId, blockers: Collection<EntityId>, hits: Int = 1): Int =
        (hits * (projected.getPower(attacker) ?: 0) - blockers.sumOf { lethalShare(projected, attacker, it) }).coerceAtLeast(0)

    /**
     * The least creature value [blockers] must throw away to survive [attackers] at [life] — the
     * price, in bodies, of living through that attack. `0.0` when blocks that cost nothing (the
     * blocker survives, or kills what it blocks) already hold the damage under [life]; `null` when
     * no assignment survives at all.
     *
     * This is the question a chump block now is really asking about the turn after: at 12 life a
     * 10/9 and a 6/4 menace need one chump (the 10/9) to live through, at 2 life they need three
     * (the 10/9 and both halves of the menace pair). "Can we survive next turn by chumping
     * everything" says yes to both and so cannot tell them apart; this can.
     *
     * Greedy rather than exact, which is enough for a comparison between two nearby plans: free
     * blocks first (biggest attacker first), then while the damage is still lethal, the single
     * chump that alone gets under [life] most cheaply, else the one preventing the most damage per
     * point of value spent. Menace takes two bodies, trample spills past toughness.
     */
    fun survivalChumpCost(
        state: GameState,
        projected: ProjectedState,
        attackers: List<EntityId>,
        blockers: List<EntityId>,
        life: Int,
    ): Double? {
        if (life <= 0) return null
        val used = mutableSetOf<EntityId>()
        val open = mutableListOf<EntityId>()
        var damage = 0
        val needed = { attacker: EntityId -> if (Keyword.MENACE.name in projected.getKeywords(attacker)) 2 else 1 }
        val power = { attacker: EntityId -> (projected.getPower(attacker) ?: 0).coerceAtLeast(0) }

        for (attacker in attackers.filter { power(it) > 0 }.sortedByDescending(power)) {
            val legal = getValidBlockersFor(state, projected, attacker, blockers)
            if (legal.size < needed(attacker)) {
                damage += power(attacker)
                continue
            }
            val free = legal.filter { it !in used && isWorthwhileBlock(state, projected, attacker, it) }
                .sortedBy { creatureValue(state, projected, it) }
                .take(needed(attacker))
            if (free.size == needed(attacker)) {
                used.addAll(free)
                damage += trampleOverflowIfAny(projected, attacker, free)
            } else {
                open.add(attacker)
                damage += power(attacker)
            }
        }

        var cost = 0.0
        while (damage >= life) {
            data class Chump(val attacker: EntityId, val bodies: List<EntityId>, val prevented: Int, val price: Double)
            val options = open.mapNotNull { attacker ->
                val count = needed(attacker)
                val pool = getValidBlockersFor(state, projected, attacker, blockers).filter { it !in used }
                if (pool.size < count) return@mapNotNull null
                val bodies = if (Keyword.TRAMPLE.name in projected.getKeywords(attacker)) {
                    pool.sortedByDescending { projected.getToughness(it) ?: 0 }.take(count)
                } else {
                    pool.sortedBy { creatureValue(state, projected, it) }.take(count)
                }
                val prevented = power(attacker) - trampleOverflowIfAny(projected, attacker, bodies)
                if (prevented <= 0) return@mapNotNull null
                // A body is never free: a 0-value token still stops being a blocker afterwards.
                Chump(attacker, bodies, prevented, bodies.sumOf { creatureValue(state, projected, it).coerceAtLeast(0.25) })
            }
            if (options.isEmpty()) return null
            val pick = options.filter { damage - it.prevented < life }.minByOrNull { it.price }
                ?: options.maxBy { it.prevented / it.price }
            damage -= pick.prevented
            cost += pick.price
            used.addAll(pick.bodies)
            open.remove(pick.attacker)
        }
        return cost
    }

    private fun trampleOverflowIfAny(projected: ProjectedState, attacker: EntityId, blockers: List<EntityId>): Int =
        if (Keyword.TRAMPLE.name in projected.getKeywords(attacker)) trampleSpill(projected, attacker, blockers) else 0

    /**
     * Get creatures controlled by [playerId] that can actually attack
     * (not tapped, no summoning sickness unless haste, no defender).
     */
    fun getCreaturesThatCanAttack(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId
    ): List<EntityId> {
        return projected.getBattlefieldControlledBy(playerId).filter { canAttack(state, projected, playerId, it) }
    }

    /**
     * Whether [entityId] of [playerId]'s can attack this turn — the check
     * [getCreaturesThatCanAttack] makes of each creature. [ignoreTapped] judges a tapped one as the
     * untapped creature something is about to make it (an untap riding on a keyword grant).
     */
    fun canAttack(
        state: GameState,
        projected: ProjectedState,
        playerId: EntityId,
        entityId: EntityId,
        ignoreTapped: Boolean = false,
        /** Judge the creature as if it already had haste — for a grant that is about to give it. */
        ignoreSummoningSickness: Boolean = false,
    ): Boolean {
        val entity = state.getEntity(entityId)
        return projected.getController(entityId) == playerId &&
            projected.isCreature(entityId) &&
            (ignoreTapped || entity?.has<TappedComponent>() != true) &&
            !projected.cantAttack(entityId) &&
            Keyword.DEFENDER.name !in projected.getKeywords(entityId) &&
            (ignoreSummoningSickness ||
                entity?.has<com.wingedsheep.engine.state.components.battlefield.SummoningSicknessComponent>() != true ||
                Keyword.HASTE.name in projected.getKeywords(entityId) ||
                projected.canAttackAsThoughHasty(entityId))
    }

    /**
     * Life-scaled trade willingness threshold, inspired by Forge's `diff` variable.
     *
     * At high life, we're conservative (only trade when the blocker is significantly
     * more valuable). At low life, we accept even trades or slight downtrades because
     * every point of damage matters more.
     *
     * Returns a ratio: our creature's value must be <= blockerValue * ratio to accept the trade.
     * Higher ratio = more willing to trade (e.g., 1.5 means we'll trade our 6-value creature
     * for their 4-value blocker).
     */
    fun tradeWillingnessRatio(myLife: Int): Double {
        // At 20 life: 0.5 (only accept trades where blocker >= 50% our value)
        // At 10 life: 0.75 (accept trades where blocker >= 75% our value)
        // At 5 life:  1.0 (accept even trades)
        // At 3 life:  1.3 (accept slight downtrades)
        return when {
            myLife >= 20 -> 0.5
            myLife >= 15 -> 0.6
            myLife >= 10 -> 0.75
            myLife >= 7 -> 0.9
            myLife >= 5 -> 1.0
            myLife >= 3 -> 1.3
            else -> 1.5 // desperate — accept bad trades
        }
    }

    // ── Combat Trick Estimation ─────────────────────────────────────────

    // ── Profitable Attack Analysis ───────────────────────────────────────

    /**
     * Returns true if attacking with [attacker] is "profitable" — meaning every possible
     * blocking response by the opponent is worse for them than just taking the damage.
     *
     * An attack is profitable when for every valid blocker:
     * - If the blocker can kill the attacker: the blocker's value exceeds the attacker's value
     *   (opponent trades down)
     * - If the blocker survives: blocking only prevents damage, not worth tying up a creature
     *   (skipped — this case is handled by local search)
     *
     * In short: no opponent creature can profitably trade with or eat the attacker.
     */
    fun isProfitableAttack(
        state: GameState,
        projected: ProjectedState,
        attacker: EntityId,
        opponentBlockers: List<EntityId>,
        cardRegistry: CardRegistry? = null,
        myCreatureCount: Int = 0,
        opponentCreatureCount: Int = 0
    ): Boolean {
        val attackerValue = creatureValue(state, projected, attacker)
        val aPower = projected.getPower(attacker) ?: 0
        if (aPower <= 0) return false

        val validBlockers = opponentBlockers.filter { canBeBlockedBy(state, projected, attacker, it, cardRegistry) }
        if (validBlockers.isEmpty()) return true // unblockable = always profitable

        // When we have more creatures, even trades thin the opponent's board faster
        val hasCreatureAdvantage = myCreatureCount > opponentCreatureCount

        for (blocker in validBlockers) {
            val blockerKillsUs = wouldKillInCombat(state, projected, blocker, attacker)
            if (!blockerKillsUs) continue // blocker can't kill us — opponent just absorbs damage, not a problem

            // Blocker can kill us — is the trade favorable for us?
            val blockerValue = creatureValue(state, projected, blocker)
            val weKillBlocker = wouldKillInCombat(state, projected, attacker, blocker)

            if (weKillBlocker) {
                // Mutual trade: profitable if their creature is worth more,
                // or if we have more creatures (even trades favor the larger army)
                if (blockerValue >= attackerValue && !hasCreatureAdvantage) return false
            } else {
                // They kill us and survive — bad for us
                return false
            }
        }

        return true
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    fun creatureValue(state: GameState, projected: ProjectedState, entityId: EntityId): Double {
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return 0.0
        return com.wingedsheep.ai.engine.evaluation.BoardPresence.permanentValue(state, projected, entityId, card)
    }

    /**
     * Intrinsic creature value for combat trade evaluation, ignoring state
     * multipliers (tapped, summoning sickness, damage). Attacking creatures
     * are always tapped, so using [creatureValue] would undervalue them.
     */
    fun combatTradeValue(projected: ProjectedState, entityId: EntityId): Double {
        val power = (projected.getPower(entityId) ?: 0).toDouble()
        val toughness = (projected.getToughness(entityId) ?: 0).toDouble()
        val keywords = projected.getKeywords(entityId)
        var value = power * 1.0 + toughness * 0.4
        if (Keyword.FLYING.name in keywords) value += 1.5 + power * 0.3
        if (Keyword.DEATHTOUCH.name in keywords) value += 2.0
        if (Keyword.FIRST_STRIKE.name in keywords) value += 1.0 + power * 0.2
        if (Keyword.DOUBLE_STRIKE.name in keywords) value += 2.0 + power * 0.5
        if (Keyword.LIFELINK.name in keywords) value += 0.5 + power * 0.3
        if (Keyword.TRAMPLE.name in keywords) value += 0.5 + power * 0.2
        if (Keyword.INDESTRUCTIBLE.name in keywords) value += 3.0
        if (Keyword.HEXPROOF.name in keywords) value += 1.5
        if (Keyword.VIGILANCE.name in keywords) value += 0.8
        if (Keyword.EXALTED.name in keywords) value += com.wingedsheep.ai.engine.evaluation.BoardPresence.EXALTED_INSTANCE_VALUE
        return value
    }

    /**
     * Get opponent's untapped creatures that could block.
     */
    fun getOpponentUntappedCreatures(
        state: GameState,
        projected: ProjectedState,
        opponentId: EntityId
    ): List<EntityId> {
        return projected.getBattlefieldControlledBy(opponentId).filter { entityId ->
            projected.isCreature(entityId) &&
                state.getEntity(entityId)?.has<TappedComponent>() != true
        }
    }

    /**
     * Estimate damage the opponent could deal on their next attack through our optimal blocking.
     * Includes every non-defender creature that will be untapped for it — tapped ones too, since
     * they untap on their turn — giving a conservative (worst-case) estimate.
     *
     * The exception is a tapped creature that doesn't untap during its controller's untap step
     * (an Infinite Coursework on it): it can't attack next turn. Counting it made staying home
     * read as lethal in game `ee882769`, and with every plan "dead" the AI attacked away the
     * blockers that would have kept it alive.
     */
    fun estimateNextTurnDamage(
        state: GameState,
        projected: ProjectedState,
        opponentId: EntityId,
        myBlockers: List<EntityId>,
        chumpBlocks: Boolean = true,
        stackOnTramplers: Boolean = false,
        cardRegistry: CardRegistry? = null,
    ): Int {
        val opponentAttackers = nextTurnAttackers(state, projected, opponentId)
        if (opponentAttackers.isEmpty()) return 0
        return calculateDamageThroughOptimalBlocking(state, projected, opponentAttackers, myBlockers, chumpBlocks, stackOnTramplers, cardRegistry)
    }

    /**
     * The creatures [opponentId] can swing with on its next turn: no defender, and untapped by
     * then — a tapped one untaps unless it doesn't untap during its controller's untap step.
     */
    fun nextTurnAttackers(state: GameState, projected: ProjectedState, opponentId: EntityId): List<EntityId> =
        projected.getBattlefieldControlledBy(opponentId).filter { entityId ->
            projected.isCreature(entityId) &&
                Keyword.DEFENDER.name !in projected.getKeywords(entityId) &&
                (state.getEntity(entityId)?.has<TappedComponent>() != true || !projected.doesntUntapDuringUntapStep(entityId))
        }

    /**
     * Combat damage [sourceId] can still deal [defenderId] before [defenderId] loses to commander
     * damage (CR 903.10a — the format's threshold, 21 in Commander, from one commander over the
     * game). Null when the format has no commander damage or [sourceId] is not a commander (a
     * token copy of one never is).
     *
     * Commander damage is a second life total per opposing commander, and the AI's lethal checks
     * read only the first: production game `1cca8ef9` died at 11 life to a sixteenth point of
     * commander damage it could have chump-blocked.
     */
    fun commanderDamageRoom(state: GameState, sourceId: EntityId, defenderId: EntityId): Int? {
        val threshold = state.format.commanderDamageThreshold ?: return null
        val source = state.getEntity(sourceId) ?: return null
        if (!source.has<CommanderComponent>() || source.has<TokenComponent>()) return null
        return threshold - state.commanderDamageOf(sourceId, defenderId)
    }

    /**
     * Whether one of [attackers] alone, through [defenderBlockers]' best blocks, deals [defenderId]
     * the commander damage it still has room for ([commanderDamageRoom]) — the commander-damage
     * twin of "this attack is lethal", which life totals cannot see. [dealtSoFar] is commander
     * damage the caller expects before this swing that the state does not hold yet (this combat's,
     * when pricing the attack after it). False outside commander formats.
     */
    fun commanderDamageLethal(
        state: GameState,
        projected: ProjectedState,
        attackers: List<EntityId>,
        defenderId: EntityId,
        defenderBlockers: List<EntityId>,
        chumpBlocks: Boolean = true,
        stackOnTramplers: Boolean = false,
        dealtSoFar: (EntityId) -> Int = { 0 },
    ): Boolean {
        if (state.format.commanderDamageThreshold == null) return false
        return attackers.any { attacker ->
            val room = (commanderDamageRoom(state, attacker, defenderId) ?: return@any false) - dealtSoFar(attacker)
            room <= 0 || calculateDamageThroughOptimalBlocking(
                state, projected, listOf(attacker), defenderBlockers, chumpBlocks, stackOnTramplers,
            ) >= room
        }
    }

    /**
     * Would attacking with every creature be lethal even through the opponent's best blocks?
     *
     * Three tiers of certainty, cheapest first: total power below their life can never be lethal;
     * guaranteed evasive damage alone can be; otherwise price the whole attack against optimal
     * blocking. Pure combat math — no simulation — which is what lets both [CombatSeed] and a
     * rollout playout ask the question.
     */
    fun isLethalAttack(
        state: GameState,
        projected: ProjectedState,
        attackers: List<EntityId>,
        opponentBlockers: List<EntityId>,
        opponentLife: Int,
        cardRegistry: CardRegistry? = null,
    ): Boolean {
        val totalPower = attackers.sumOf { (projected.getPower(it) ?: 0).coerceAtLeast(0) }
        if (totalPower < opponentLife) return false

        // Guaranteed evasive damage
        val evasiveDamage = calculateEvasiveDamage(state, projected, attackers, opponentBlockers, cardRegistry)
        if (evasiveDamage >= opponentLife) return true

        // Full simulation of optimal blocking
        val damageThrough = calculateDamageThroughOptimalBlocking(
            state, projected, attackers, opponentBlockers, cardRegistry = cardRegistry
        )
        return damageThrough >= opponentLife
    }
}
