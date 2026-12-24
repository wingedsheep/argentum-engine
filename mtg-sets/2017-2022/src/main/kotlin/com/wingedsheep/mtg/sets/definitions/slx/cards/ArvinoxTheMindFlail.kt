package com.wingedsheep.mtg.sets.definitions.slx.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.references.Player

val ArvinoxTheMindFlail = card("Arvinox, the Mind Flail") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Enchantment Creature — Horror"
    power = 9
    toughness = 9
    oracleText = "Arvinox isn't a creature unless you control three or more permanents you don't own.\n" +
        "At the beginning of your end step, exile the bottom card of each opponent's library face down. " +
        "For as long as those cards remain exiled, you may look at them, you may cast permanent spells " +
        "from among them, and you may spend mana as though it were mana of any color to cast those spells."

    staticAbility {
        ability = RemoveCardType("CREATURE")
        condition = Conditions.Not(Conditions.YouControlAtLeast(3, GameObjectFilter.Permanent.youDontOwn()))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val cards = collectFrom(Player.EachOpponent) {
                gather(CardSource.BottomOfLibrary(1, Player.You))
            }
            move(
                cards, CardDestination.ToZone(Zone.EXILE),
                faceDown = FaceDownMode.HIDDEN, lookableInExile = true
            )
            run(Effects.GrantMayPlayFromExile(
                cards, MayPlayExpiry.Permanent,
                withAnyManaColor = true, nonLandOnly = true,
                castSpellTypes = CardType.entries.filter { it.isPermanent }.toSet()
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Nikola Matkovic"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c83542de-38ca-4aad-acba-189374be37e2.jpg?1783923612"
        ruling("2024-11-08", "For the purposes of deck construction, format legality, and all rules, abilities, and effects that refer to a card’s name, this card’s name is the same as that of Mind Flayer, the Shadow.")
    }
}
