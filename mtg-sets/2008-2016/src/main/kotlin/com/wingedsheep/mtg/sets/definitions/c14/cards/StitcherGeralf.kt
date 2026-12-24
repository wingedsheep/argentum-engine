package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val StitcherGeralf = card("Stitcher Geralf") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 4
    oracleText = "{2}{U}, {T}: Each player mills three cards. Exile up to two creature cards put into graveyards " +
        "this way. Create an X/X blue Zombie creature token, where X is the total power of the cards " +
        "exiled this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}"), Costs.Tap)
        effect = Effects.Pipeline {
            val (milled) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                val cards = gather(CardSource.TopOfLibrary(3, Player.You, isMill = true))
                listOf(moveTracked(cards, CardDestination.ToZone(Zone.GRAVEYARD, Player.You)))
            }
            val chosen = chooseUpTo(
                2,
                from = milled,
                filter = GameObjectFilter.Creature.currentlyIn(Zone.GRAVEYARD),
                prompt = "Exile up to two creature cards milled this way",
            )
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            val power = DynamicAmounts.powerOf(exiled.asTarget(0)) + DynamicAmounts.powerOf(exiled.asTarget(1))
            run(Effects.CreateDynamicToken(
                dynamicPower = power,
                dynamicToughness = power,
                colors = setOf(Color.BLUE),
                creatureTypes = setOf("Zombie"),
                imageUri = "https://cards.scryfall.io/normal/front/d/7/d791c7af-1ba7-45ab-ad0c-be9ebc9e51f9.jpg?1783938798",
            ))
        }
        description = "{2}{U}, {T}: Each player mills three cards. Exile up to two creature cards put into graveyards " +
            "this way. Create an X/X blue Zombie creature token, where X is the total power of the cards exiled this way."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "17"
        artist = "Karla Ortiz"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/156945db-4575-48ae-b9c9-e3b341353cd7.jpg?1783938871"
        ruling("2014-11-07", "“Exiled this way” refers to the exile instruction that's part of the ability's effect. If the cards each player would put into their graveyard are exiled because of a replacement effect, those cards won't be in the graveyards to be exiled by the next part of the ability. In this case, the value of X will be 0. You'll put a 0/0 token onto the battlefield, then that token will die and subsequently cease to exist (unless something else raises its toughness above 0).")
    }
}
