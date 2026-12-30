package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val RoseNoble = card("Rose Noble") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human"
    power = 2
    toughness = 3
    oracleText = "Ward {2}\n" +
        "Whenever you cast a Doctor spell or creature spell with doctor's companion, draw a card.\n" +
        "Doctor's companion (You can have two commanders if the other is the Doctor.)"

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))
    keywordAbility(KeywordAbility.doctorsCompanion())

    triggeredAbility {
        trigger = Triggers.you.casts(
            GameObjectFilter.Any.withSubtype("Doctor") or
                GameObjectFilter.Creature.withStatePredicate(StatePredicate.HasDoctorsCompanion)
        )
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1580"
        artist = "Justyna Dura"
        flavorText = "The daughter of a time traveler, ready for adventures of her own."
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39edd98a-2ee9-4799-9194-5b5a3efb6255.jpg?1783913388"
    }
}
