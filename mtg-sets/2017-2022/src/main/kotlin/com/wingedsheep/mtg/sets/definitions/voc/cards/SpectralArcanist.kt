package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.references.Player

val SpectralArcanist = card("Spectral Arcanist") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit Wizard"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, you may cast an instant or sorcery spell with mana value less than or " +
        "equal to the number of Spirits you control from a graveyard without paying its mana cost. If that " +
        "spell would be put into a graveyard, exile it instead."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val eligible = gather(
                Zone.GRAVEYARD, Player.Each,
                GameObjectFilter.InstantOrSorcery.manaValueAtMostDynamic(
                    DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype(Subtype.SPIRIT)).count()
                )
            )
            val chosen = chooseSpell(eligible, prompt = "You may cast an instant or sorcery for free")
            run(Effects.CastFromCollectionWithoutPayingCost(chosen, insteadOfGraveyard = AfterResolveDestination.EXILE))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Johan Grenier"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f65bb20b-e207-49da-9d15-a8718b53783e.jpg?1783925003"
        ruling("2021-11-19", "If you choose to cast the spell, you must do so as Spectral Arcanist's ability is resolving. You can't wait and cast it later.")
        ruling("2021-11-19", "If you cast a spell with X in its mana cost this way, you must choose 0 as the value for X.")
        ruling("2021-11-19", "If you cast a spell without paying its mana cost, you may choose to pay additional costs (such as kicker) but not alternative costs (such as flashback).")
    }
}
