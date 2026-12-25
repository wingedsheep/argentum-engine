package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CarmenCruelSkymarcher = card("Carmen, Cruel Skymarcher") {
    manaCost = "{3}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Vampire Soldier"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever a player sacrifices a permanent, put a +1/+1 counter on Carmen and you gain 1 life.\n" +
        "Whenever Carmen attacks, return up to one target permanent card with mana value less than or " +
        "equal to Carmen's power from your graveyard to the battlefield."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.sacrifices()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.GainLife(1)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.Permanent.manaValueAtMostDynamic(DynamicAmounts.sourcePower()).ownedByYou(), zone = Zone.GRAVEYARD), optional = true)
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0e07f8a-5290-47c4-a93d-0c3a14afebd3.jpg?1783913936"
        ruling("2023-11-10", "If a permanent is sacrificed to pay a cost of a spell or ability, Carmen, Cruel Skymarcher's second ability will resolve before that spell or ability. Conversely, if a permanent is sacrificed during the resolution of a spell or ability, that spell or ability will finish resolving before Carmen, Cruel Skymarcher's second ability is put onto the stack.")
        ruling("2023-11-10", "If another effect causes Carmen, Cruel Skymarcher's power to be less than the mana value of the target card as its last ability tries to resolve, the target is illegal. You won't return the target card to the battlefield.")
        ruling("2023-11-10", "If you sacrifice Carmen, Cruel Skymarcher, its second ability will still trigger.")
    }
}
