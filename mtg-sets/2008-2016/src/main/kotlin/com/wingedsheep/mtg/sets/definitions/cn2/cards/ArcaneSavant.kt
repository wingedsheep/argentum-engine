package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftField
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val ArcaneSavant = card("Arcane Savant") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "Before you shuffle your deck to start the game, you may reveal this card from your deck and exile an instant or sorcery card you drafted that isn't in your deck.\n" +
        "When this creature enters, copy a card you exiled with cards named Arcane Savant. You may cast the copy without paying its mana cost."

    draftAbility = DraftAbility.ARCANE_SAVANT

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val noted = GameObjectFilter.InstantOrSorcery.inDraftRecord(DraftAbility.ARCANE_SAVANT, DraftField.EXILED)
            val exiled = gather(Zone.EXILE, Player.You, noted)
            ifNotEmpty(exiled) {
                val chosen = chooseExactly(1, exiled, prompt = "Choose an exiled card to copy")
                val copy = copyCard(chosen.asTarget(0))
                run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(copy)))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e7466e5-9443-4b38-a7e9-e0d615a35667.jpg?1783937360"
        ruling("2016-08-23", "If you have more than one Arcane Savant in your deck, you may reveal any number of them and exile that many instant or sorcery cards you drafted that aren't in your deck.")
        ruling("2016-08-23", "As Arcane Savant's last ability resolves, if there are multiple cards you exiled with cards named Arcane Savant, you choose one of them to copy.")
        ruling("2016-08-23", "You can't pay any alternative costs the card has. You can pay additional costs, and if the spell has any mandatory additional costs, you must pay those.")
        ruling("2016-08-23", "If the copied card has {X} in its mana cost, you must choose 0 as its value when casting the copy.")
        ruling("2016-08-23", "The copy is created in and cast from exile. You cast the copy during the resolution of Arcane Savant's last ability. You ignore any timing restrictions based on the card type of the card you copied. However, you must still follow any other timing restrictions, such as \"Cast [this spell] only during combat.\"")
    }
}
