package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DroningBureaucrats = card("Droning Bureaucrats") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Advisor"
    power = 1
    toughness = 4
    oracleText = "{X}, {T}: Each creature with mana value X can't attack or block this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val group = GroupFilter(GameObjectFilter.Creature.manaValueEqualsDynamic(DynamicAmounts.xValue()))
        effect = Effects.CantAttackGroup(group) then Effects.CantBlockGroup(group)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Kev Walker"
        flavorText = "\" . . . and you must also apply for an application license, file documents 136(iv) and 22-C and -D in triplicate, pay all requisite fees, request a . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/7/5/756eb23a-c6de-439a-b83d-e694cfae7ccb.jpg"
        ruling("2006-02-01", "Creature lands and most token creatures have mana value 0. If a creature on the battlefield has {X} in its mana cost, treat X as 0.")
        ruling("2006-02-01", "Droning Bureaucrats's ability affects all creatures with mana value equal to exactly X, regardless of whether they were on the battlefield at the time the ability resolved. For example, if the ability resolves with an X of 4, then Giant Solifuge is put onto the battlefield, the Solifuge can't attack or block that turn.")
        ruling("2006-02-01", "If you use Droning Bureaucrats's ability after you have declared attackers but before your opponent declares blockers, the restriction will apply to only your opponent's creatures. Creatures that are already attacking will be unaffected.")
    }
}
