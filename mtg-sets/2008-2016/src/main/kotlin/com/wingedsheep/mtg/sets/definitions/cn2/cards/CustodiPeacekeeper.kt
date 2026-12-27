package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.DynamicAmounts

val CustodiPeacekeeper = card("Custodi Peacekeeper") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 3
    oracleText = "Reveal this card as you draft it and note how many cards you've drafted this draft round, including this card.\n" +
        "{W}, {T}: Tap target creature with power less than or equal to the highest number you noted for cards named Custodi Peacekeeper."

    draftAbility = DraftAbility.CUSTODI_PEACEKEEPER

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val high = DynamicAmounts.draftCount(DraftAbility.CUSTODI_PEACEKEEPER)
        val creature = target(TargetFilter.Creature.powerAtMostDynamic(high))
        effect = Effects.Tap(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "14"
        artist = "Anthony Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/add304ab-7a45-40c4-96eb-e32a285c2a50.jpg?1783937365"
        ruling("2016-08-23", "For example, if you draft Custodi Peacekeeper as the third card in a draft round and then another one as the sixth card in a draft round, each Custodi Peacekeeper's ability could tap a creature with power 6 or less.")
        ruling("2016-08-23", "If you gain control of a Custodi Peacekeeper, but you didn't draft one, the highest noted number is considered to be 0. You can only use it to tap creatures with power 0 or less.")
    }
}
