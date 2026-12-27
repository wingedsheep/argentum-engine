package com.wingedsheep.mtg.sets.definitions.ymkm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ExcogitatorSphinx = card("Excogitator Sphinx") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sphinx Detective"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever one or more creatures you control deal combat damage to a player, investigate.\n" +
        "{1}, Sacrifice a Clue: Seek an instant or sorcery card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl()).dealCombatDamageToAPlayer()
        effect = Effects.Investigate()
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype("Clue"))
        )
        effect = Patterns.Library.seek(GameObjectFilter.InstantOrSorcery)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Aaron Miller"
        flavorText = "She weaves overlooked strands of detail into a tapestry of truth."
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01e84fa1-17d2-4068-96a6-0bed3c1e8fb1.jpg?1793873639"
    }
}
