package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val PowerDepot = card("Power Depot") {
    colorIdentity = ""
    typeLine = "Artifact Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {C}.\n" +
        "{T}: Add one mana of any color. Spend this mana only to cast artifact spells or activate abilities of artifacts.\n" +
        "Modular 1"

    replacementEffect(EntersTapped())
    modular(1)

    activatedAbility {
        cost = Costs.Tap
        manaAbility = true
        effect = Effects.AddColorlessMana(1)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(
            1,
            restriction = ManaRestriction.CardTypeSpellsOrAbilitiesOnly(
                cardType = CardType.ARTIFACT,
                allowSpells = true,
                allowAbilities = true,
                permanentSourcesOnly = true,
            )
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "251"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/032eba04-0a63-4823-85e1-64861330a8d7.jpg?1783926795"
        ruling("2021-06-18", "Yes, this land enters the battlefield with a +1/+1 counter, which does nothing while it's a land. When it's put into the graveyard from the battlefield, you may put its +1/+1 counters onto target artifact creature, no matter what Power Depot's card types are at the time.")
        ruling("2021-06-18", "If Power Depot is a creature and gets enough -1/-1 counters put on it to cause it to go to the graveyard, modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
        ruling("2021-06-18", "Power Depot is a land, so it can only be played as a land. It cannot be cast as a spell.")
        ruling("2021-06-18", "The mana produced by the last activated ability can't be spent to activate abilities of artifact cards in other zones, such as cycling or unearth costs.")
    }
}
