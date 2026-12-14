package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Voidstone Gargoyle
 * {3}{W}{W}
 * Creature — Gargoyle
 * 3/3
 * Flying
 * As this creature enters, choose a nonland card name.
 * Spells with the chosen name can't be cast.
 * Activated abilities of sources with the chosen name can't be activated.
 *
 * Meddling Mage's cast ban and Phyrexian Revoker's activation lock on one chosen name. The lock has
 * no mana-ability exception, and "sources" reaches cards in every zone.
 */
val VoidstoneGargoyle = card("Voidstone Gargoyle") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Gargoyle"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "As this creature enters, choose a nonland card name.\n" +
        "Spells with the chosen name can't be cast.\n" +
        "Activated abilities of sources with the chosen name can't be activated."

    keywords(Keyword.FLYING)

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.CARD_NAME,
            cardNamePool = CardNamePool.NONLAND,
        )
    )

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.Each,
            spellFilter = GameObjectFilter.Any.namedFromChosenComponent(),
        )
    }

    staticAbility {
        ability = PreventActivatedAbilities(
            filter = GameObjectFilter.Any.namedFromChosenComponent(),
            anyZone = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/583741a1-0faf-4fb3-8536-b9b1cc8a3b6f.jpg?1783943167"
        ruling("2007-02-01", "The named card can be cast face down.")
        ruling("2007-02-01", "You can name either half of a split card, but not both. If you do so, that half (and both halves, if the split card has fuse) can’t be cast. The other half is unaffected.")
        ruling("2007-02-01", "Voidstone Gargoyle stops activated abilities that are mana abilities from being activated, unlike Pithing Needle.")
        ruling("2007-07-15", "Activated abilities of copies of a spell with that name (such as Lightning Storm) cannot be activated.")
    }
}
