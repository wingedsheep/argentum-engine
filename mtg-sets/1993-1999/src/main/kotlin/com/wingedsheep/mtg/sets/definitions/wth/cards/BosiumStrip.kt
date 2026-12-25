package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastThisWayExile
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BosiumStrip = card("Bösium Strip") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Until end of turn, you may cast instant and sorcery spells from the top of your " +
        "graveyard. If a spell cast this way would be put into a graveyard, exile it instead."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.GrantStaticAbility(
            MayCastFromGraveyard(
                filter = GameObjectFilter.InstantOrSorcery,
                topOnly = true,
                exileCastThisWay = CastThisWayExile.INSTEAD_OF_ANY_GRAVEYARD
            ),
            target = EffectTarget.Controller
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "147"
        artist = "Steve Luke"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/3884bede-df28-42e8-9ac9-ae03118b1985.jpg?1783946716"
    }
}
