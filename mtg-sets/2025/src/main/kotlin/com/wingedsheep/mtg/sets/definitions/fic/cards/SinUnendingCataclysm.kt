package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersRemovingCounters
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SinUnendingCataclysm = card("Sin, Unending Cataclysm") {
    manaCost = "{5}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Leviathan Avatar"
    power = 5
    toughness = 5
    oracleText = "Flying, trample\n" +
        "As Sin enters, remove all counters from any number of artifacts, creatures, and enchantments. Sin " +
        "enters with X +1/+1 counters on it, where X is twice the number of counters removed this way.\n" +
        "When Sin dies, put its counters on target creature you control, then shuffle this card into its " +
        "owner's library."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    val permanents = GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Enchantment
    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.CREATURE_ON_BATTLEFIELD,
            permanentFilter = permanents,
            mayChooseNothing = true, anyNumber = true
        )
    )
    replacementEffect(
        EntersRemovingCounters(permanents, CounterType.PLUS_ONE_PLUS_ONE, chosenOnly = true, multiplier = 2)
    )

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.MoveAllLastKnownCounters(t) then
            Effects.ShuffleIntoLibrary(EffectTarget.Self, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Aldo Domínguez"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc0474b7-3d32-49b4-80c7-822de6cdbfa6.jpg?1783906341"
        ruling("2025-06-06", "If the target creature is an illegal target as Sin's last ability tries to resolve, it won't resolve and none of its effects will happen. Sin will remain in the zone it went to when it died (which is usually the graveyard).")
        ruling("2025-06-06", "Sin's last ability puts all counters that were on Sin onto the target creature, not just its +1/+1 counters.")
        ruling("2025-06-06", "Sin's last ability doesn't cause you to move counters from Sin onto the target creature. Rather, you put the same number of each kind of counter Sin had when it died onto the target creature.")
        ruling("2025-06-06", "In some unusual cases, you may end up putting the appropriate counters on more than one permanent. For example, if you control The Ozolith (\"Whenever a creature you control leaves the battlefield, if it had counters on it, put those counters on The Ozolith.\") when Sin's last ability resolves, you'll put the appropriate number of each kind of counter onto both The Ozolith and the target creature.")
    }
}
