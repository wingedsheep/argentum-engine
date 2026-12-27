package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val NivixAerieOfTheFiremind = card("Nivix, Aerie of the Firemind") {
    colorIdentity = "UR"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{2}{U}{R}, {T}: Exile the top card of your library. Until your next turn, you may cast it if it's an instant or sorcery spell."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}{R}"), Costs.Tap)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            val exiled = moveTracked(top, CardDestination.ToZone(Zone.EXILE))
            run(Effects.GrantMayPlayFromExile(
                exiled,
                expiry = MayPlayExpiry.UntilControllerStep(Step.UNTAP, includeCurrentTurn = false),
                nonLandOnly = true,
                castSpellTypes = setOf(CardType.INSTANT, CardType.SORCERY)
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "160"
        artist = "Martina Pilcerova"
        flavorText = "Niv-Mizzet's genius and vanity reverberate throughout the mirrored halls of Nivix."
        imageUri = "https://cards.scryfall.io/normal/front/3/8/3849ddda-400b-4543-8c31-941e65aa5ad1.jpg"
        ruling("2006-02-01", "\"Until your next turn\" means the effect wears off as soon as your next turn starts, even before you untap. It's basically the same as \"until the end of the turn of the player who immediately precedes you.\"")
        ruling("2006-02-01", "The card is cast using all normal rules and restrictions for casting spells. Casting it means you'll have to pay its mana cost, and it will go to the graveyard after it resolves or is countered. The only thing that's different is you're casting it from the Exile zone.")
        ruling("2006-02-01", "If you don't cast the card, it stays exiled.")
    }
}
