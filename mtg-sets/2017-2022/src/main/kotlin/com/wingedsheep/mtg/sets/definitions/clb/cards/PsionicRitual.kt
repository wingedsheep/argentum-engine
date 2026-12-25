package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PsionicRitual = card("Psionic Ritual") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Replicate—Tap an untapped Horror you control. (When you cast this spell, copy it for each time " +
        "you paid its replicate cost. You may choose new targets for the copies.)\n" +
        "Exile target instant or sorcery card from a graveyard and copy it. You may cast the copy without " +
        "paying its mana cost.\n" +
        "Exile Psionic Ritual."

    keywordAbility(KeywordAbility.replicate(Costs.additional.TapPermanents(1, GameObjectFilter.Creature.withSubtype("Horror"))))

    spell {
        val t = target(TargetFilter(GameObjectFilter.Instant or GameObjectFilter.Sorcery, zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.EXILE))
            castOneForFree(copyCards(exiled))
            run(Effects.Exile(EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "618"
        artist = "Aaron J. Riley"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31b5739a-e228-4b9a-871b-0d4684d5cf89.jpg?1783922542"
    }
}
