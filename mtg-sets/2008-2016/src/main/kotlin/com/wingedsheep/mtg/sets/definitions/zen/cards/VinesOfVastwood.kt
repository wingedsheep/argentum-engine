package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vines of Vastwood
 * {G}
 * Instant
 * Kicker {G}
 * Target creature can't be the target of spells or abilities your opponents control this turn.
 * If this spell was kicked, that creature gets +4/+4 until end of turn.
 *
 * Not hexproof: "your opponents" are the caster's, not the creature's controller's (the card's
 * ruling), so cast on an opponent's creature it stops that opponent targeting their own creature.
 * It is a [CardsInZonesCantBeTargeted] lock the caster holds for the turn, its filter pinned to
 * the targeted creature as the spell resolves (a returned creature is a new object the lock
 * no longer names).
 */
val VinesOfVastwood = card("Vines of Vastwood") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Kicker {G} (You may pay an additional {G} as you cast this spell.)\n" +
        "Target creature can't be the target of spells or abilities your opponents control this turn. " +
        "If this spell was kicked, that creature gets +4/+4 until end of turn."

    keywordAbility(KeywordAbility.kicker("{G}"))

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantStaticAbility(
            CardsInZonesCantBeTargeted(
                zones = setOf(Zone.BATTLEFIELD),
                filter = GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(creature)),
                sourceController = Player.EachOpponent
            ),
            EffectTarget.Controller
        ) then Effects.If(Conditions.WasKicked, Effects.ModifyStats(4, 4, creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "193"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8bd8b10-de86-4bb6-b49f-6ccb5297c81c.jpg?1783942129"

        ruling("2013-04-15", "This is not the same as hexproof. If, for example, you target one of your opponent's creatures, your opponents won't be able to target their own creature with spells or abilities.")
    }
}
