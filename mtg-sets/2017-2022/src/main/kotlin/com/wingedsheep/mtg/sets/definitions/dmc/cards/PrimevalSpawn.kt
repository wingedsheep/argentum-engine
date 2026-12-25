package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrimevalSpawn = card("Primeval Spawn") {
    manaCost = "{5}{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Avatar"
    power = 10
    toughness = 10
    oracleText = "If this creature would enter and it wasn't cast or no mana was spent to cast it, exile it instead.\n" +
        "Vigilance, trample, lifelink\n" +
        "When this creature leaves the battlefield, exile the top ten cards of your library. You may cast " +
        "any number of spells with total mana value 10 or less from among them without paying their mana " +
        "costs."

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.EXILE,
            appliesTo = EventPattern.ZoneChangeEvent(to = Zone.BATTLEFIELD),
            selfOnly = true,
            restrictions = listOf(Conditions.CompareAmounts(DynamicAmounts.manaSpentToCast(EffectTarget.Self), ComparisonOperator.EQ, 0))
        )
    )

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(10))
            exile(cards)
            castSpellsForFree(cards, maxTotalManaValue = 10)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Filip Burburan"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfa77c4f-b20b-40cc-9dc4-276be75109a8.jpg?1783921474"
        ruling("2022-09-09", "If the spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2022-09-09", "If an effect from a static ability would remove all abilities from Primeval Spawn if it were on the battlefield (such as that of Humility), then its first ability won’t cause it to be exiled. It will enter the battlefield as normal.")
        ruling("2022-09-09", "If an effect causes a card to enter the battlefield as a copy of Primeval Spawn and that permanent wasn’t cast or no mana was spent to cast it, that card will be exiled instead of entering the battlefield.")
        ruling("2022-09-09", "Primeval Spawn’s last ability checks the mana values and types of the spells on the stack, not the mana values and types of the cards in exile. Notably, this means that you may cast the back face of a modal double-faced card or either face of a split card as long as the spells you are casting together have a total mana value of 10 or less.")
        ruling("2022-09-09", "The spells are cast one after the other during the resolution of Primeval Spawn’s last ability. The one you cast last will be the first one to resolve.")
        ruling("2022-09-09", "As long as mana was paid for any cost to cast Primeval Spawn, it enters the battlefield as it resolves. It will not be exiled as it tries to enter the battlefield, even if its cost was reduced or a cost other than its normal mana cost was paid.")
        ruling("2022-09-09", "If a creature token that is a copy of Primeval Spawn would be put onto the battlefield, it’s put into exile instead and then ceases to exist. Creature tokens are never cast, even if the spell that created them was.")
        ruling("2022-09-09", "If you cast a spell without paying its mana cost, you can’t choose to cast it for any alternative costs. You can, however, pay any additional costs. If the spell has any mandatory additional costs, you must pay those.")
        ruling("2022-09-09", "If Primeval Spawn is exiled by its first ability as it tries to enter the battlefield, it goes directly to the exile zone without entering the battlefield first. Since it never enters or leaves the battlefield, its last ability won’t trigger.")
        ruling("2022-09-09", "Conversely, if an effect would cause Primeval Spawn to enter the battlefield as a copy of another permanent, it will enter the battlefield as a copy of that permanent whether or not it was cast or mana was spent to cast it.")
    }
}
