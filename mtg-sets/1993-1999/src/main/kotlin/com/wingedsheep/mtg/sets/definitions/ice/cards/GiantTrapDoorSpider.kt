package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GiantTrapDoorSpider = card("Giant Trap Door Spider") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Spider"
    power = 2
    toughness = 3
    oracleText = "{1}{R}{G}, {T}: Exile this creature and target creature without flying that's attacking you."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}{G}"), Costs.Tap)
        val attacker = target(TargetFilter(
            GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING).attackingPlayer(EffectTarget.Controller)
        ))
        effect = Effects.Move(EffectTarget.Self, Zone.EXILE) then Effects.Move(attacker, Zone.EXILE)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "293"
        artist = "Heather Hudson"
        flavorText = "\"So large and so quiet—a combination best avoided.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/8965dfa8-dc90-4cf2-a93b-72bf88b58936.jpg?1783947465"
        ruling("2004-10-04", "If Giant Trap Door Spider leaves the battlefield before its ability resolves, the ability will still resolve as normal. The targeted creature will be exiled.")
        ruling("2004-10-04", "If the targeted creature leaves the battlefield (or otherwise becomes an illegal target) before the ability resolves, the ability won’t resolve. Giant Trap Door Spider will remain on the battlefield.")
    }
}
