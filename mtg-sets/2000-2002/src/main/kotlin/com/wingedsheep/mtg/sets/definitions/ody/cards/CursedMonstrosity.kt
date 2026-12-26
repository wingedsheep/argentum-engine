package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val CursedMonstrosity = card("Cursed Monstrosity") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature becomes the target of a spell or ability, sacrifice it unless you discard " +
        "a land card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.PayOrSuffer(Costs.pay.Discard(GameObjectFilter.Land), SacrificeSelfEffect)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Jeff Remmer"
        flavorText = "\"Run away! It's an . . . um . . . run away!\"\n—Nomad sentry"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8de97585-3d24-4e8d-8bf9-edd75ee88443.jpg?1783945248"
    }
}
