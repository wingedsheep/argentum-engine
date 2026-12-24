package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val MuzzioVisionaryArchitect = card("Muzzio, Visionary Architect") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer"
    power = 1
    toughness = 3
    oracleText = "{3}{U}, {T}: Look at the top X cards of your library, where X is the greatest mana value among " +
        "artifacts you control. You may put an artifact card from among them onto the battlefield. Put the " +
        "rest on the bottom of your library in any order."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{U}"), Costs.Tap)
        effect = Effects.Pipeline {
            val count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).maxManaValue()
            val cards = gather(CardSource.TopOfLibrary(count))
            val (artifact, rest) = chooseUpToSplit(
                1, cards, filter = GameObjectFilter.Artifact, showAllCards = true,
                prompt = "You may put an artifact onto the battlefield",
                selectedLabel = "Put onto the battlefield", remainderLabel = "Put on the bottom"
            )
            move(artifact, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            toLibraryBottom(rest)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "23"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/170926b9-4bfa-4a9b-a297-db1672bc48d9.jpg?1783939377"
        ruling("2014-05-29", "The value of X is determined as the ability resolves. If, at that time, you control no artifacts, you won't look at any cards.")
    }
}
