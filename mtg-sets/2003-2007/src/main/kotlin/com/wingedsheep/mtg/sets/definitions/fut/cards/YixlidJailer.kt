package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.LoseAllAbilities

/**
 * Yixlid Jailer — Future Sight #93
 * {1}{B} · Creature — Zombie Wizard · 2/1
 *
 * Cards in graveyards lose all abilities.
 */
val YixlidJailer = card("Yixlid Jailer") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Wizard"
    oracleText = "Cards in graveyards lose all abilities."
    power = 2
    toughness = 1

    staticAbility {
        ability = LoseAllAbilities.cardsInGraveyards()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "93"
        artist = "Matt Cavotta"
        flavorText = "I have an eternity to know the souls who are bound here, to behold their every facet. But moments from now they will be gagged and masked, and they shall be known by none other."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff6ba6a5-942d-44ff-87a9-3febf0b7e39b.jpg?1783943108"
        ruling("2021-03-19", "If an ability triggers when the object that has it is put into a graveyard from the battlefield, that ability triggers from the battlefield and isn't affected by Yixlid Jailer.")
        ruling("2021-03-19", "If an ability triggers when the object that has it is put into a graveyard from anywhere other than the battlefield, such as Krosan Tusker or Narcomoeba, that ability triggers from the graveyard. Yixlid Jailer stops those abilities from triggering at all. This includes abilities that trigger when a card is put into a graveyard \"from anywhere,\" even if that card was on the battlefield.")
        ruling("2021-03-19", "Some replacement effects cause a card to be put somewhere else instead of being put into a graveyard (such as that of Darksteel Colossus). These effects mean the card is never actually put into the graveyard, so Yixlid Jailer doesn't affect that ability.")
        ruling("2021-03-19", "Some cards have abilities that apply \"as [this card] enters the battlefield\" or state that \"[this card] enters the battlefield with\" counters. Although these cards won't have these abilities in the graveyard, they will be applied if the cards are put onto the battlefield from the graveyard (due to Zombify, perhaps). What matters is that these cards will have these abilities on the battlefield.")
        ruling("2021-03-19", "If a card with changeling is in a graveyard, it still has all creature types.")
        ruling("2021-03-19", "If a card in a graveyard has an ability that defines a * in its power or toughness, that * is 0. For example, Tarmogoyf is a 0/1 creature card in your graveyard while you control Yixlid Jailer.")
        ruling("2021-03-19", "If a spell or ability allows you to cast a spell from your graveyard, the first step in doing so is to move it to the stack. That spell's additional and alternative costs may be applied. However, if a card's own ability allows you to cast it from your graveyard (such as a flashback ability) Yixlid Jailer stops that ability.")
    }
}
