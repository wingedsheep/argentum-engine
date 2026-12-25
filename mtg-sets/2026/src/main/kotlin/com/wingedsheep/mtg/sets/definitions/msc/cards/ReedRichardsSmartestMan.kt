package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DrawStepFirstCard
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.NoMaximumHandSize
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.references.Player

val ReedRichardsSmartestMan = card("Reed Richards, Smartest Man") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Scientist Hero"
    power = 2
    toughness = 4
    oracleText = "Reach\n" +
        "You have no maximum hand size.\n" +
        "The first time you would draw a card each turn except the first card you draw during each of your " +
        "draw steps, you draw four cards instead."

    keywords(Keyword.REACH)

    staticAbility {
        ability = NoMaximumHandSize()
    }

    replacementEffect(
        ReplaceDrawWith(
            replacementEffect = Effects.DrawCards(4),
            appliesTo = EventPattern.DrawEvent(
                player = Player.You, firstInDrawStep = DrawStepFirstCard.EXCLUDED, firstOutsideNormalDraw = true
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "636"
        artist = "David Palumbo"
        flavorText = "\"I believe that if you look hard enough, everything has an answer.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/4/040dfd14-57e1-4f28-a42b-6d8874b44fea.jpg?1783903069"
    }
}
