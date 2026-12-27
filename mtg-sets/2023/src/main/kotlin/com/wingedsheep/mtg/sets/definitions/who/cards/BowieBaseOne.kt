package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BowieBaseOne = card("Bowie Base One") {
    colorIdentity = ""
    typeLine = "Plane — Mars"
    oracleText = "At the beginning of your end step, goad target creature controlled by the player to your left. (Until your next turn, that creature attacks each combat if able and attacks a player other than you if able.)\nWhenever chaos ensues, target creature gains islandwalk until end of turn. (It can't be blocked as long as defending player controls an Island.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val left = EffectTarget.PlayerRef(Player.Neighbor(SeatDirection.LEFT))
        val creature = target(TargetFilter(GameObjectFilter.Creature.targetPlayerControls(left)))
        effect = Effects.Goad(creature)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.GrantKeyword(Keyword.ISLANDWALK, target(TargetFilter.Creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "571"
        artist = "Calder Moore"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22e3ec5a-4bd5-452f-873a-3801253754dd.jpg?1783914484"
    }
}
