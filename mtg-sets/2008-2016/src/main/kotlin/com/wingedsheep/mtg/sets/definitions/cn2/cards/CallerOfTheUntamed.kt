package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftField
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CallerOfTheUntamed = card("Caller of the Untamed") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman"
    power = 2
    toughness = 4
    oracleText = "Before you shuffle your deck to start the game, you may reveal this card from your deck and exile a creature card you drafted that isn't in your deck.\n" +
        "{X}, {T}: Create a token that's a copy of a card you exiled with cards named Caller of the Untamed. X is the mana value of that card."

    draftAbility = DraftAbility.CALLER_OF_THE_UNTAMED

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val noted = GameObjectFilter.Creature.inDraftRecord(DraftAbility.CALLER_OF_THE_UNTAMED, DraftField.EXILED)
        val chosen = xFromExiledCard(noted)
        effect = Effects.CreateTokenCopyOfTarget(target = chosen)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Iain McCaig"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c62f25d9-7eb2-491e-ba7b-b71e49ee87b4.jpg?1783937345"
        ruling("2016-08-23", "If you have more than one Caller of the Untamed in your deck, you may reveal any number of them and exile that many creature cards you drafted that aren’t in your deck. You’ll choose which one to copy at the time you choose the value of X while activating the ability.")
        ruling("2016-08-23", "If there is an {X} in the mana cost of the exiled creature card, that X is 0. Don’t confuse it with the {X} in the activation cost of Caller of the Untamed’s ability.")
    }
}
