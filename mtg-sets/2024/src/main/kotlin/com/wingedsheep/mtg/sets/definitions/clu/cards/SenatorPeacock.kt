package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SenatorPeacock = card("Senator Peacock") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Advisor"
    power = 3
    toughness = 4
    oracleText = "Artifacts you control are Clues in addition to their other types and have \"{2}, Sacrifice this artifact: Draw a card.\"\n" +
        "Whenever you sacrifice a Clue, target creature can't be blocked this turn."

    val artifacts = GroupFilter(GameObjectFilter.Artifact.youControl())

    staticAbility {
        ability = GrantSubtype("Clue", artifacts)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            grantedActivatedAbility {
                cost = Costs.Composite(Costs.Mana("{2}"), Costs.SacrificeSelf)
                effect = Effects.DrawCards(1)
            },
            artifacts
        )
    }

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Permanent.withSubtype("Clue"))
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Aurore Folny"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/8778b33c-efab-4b65-b6e3-f0e3d1d8f937.jpg?1783912585"
        ruling("2024-02-02", "If Senator Peacock somehow becomes an artifact, it will also be a Clue.")
        ruling("2024-02-02", "If an effect refers to a Clue, it means any Clue artifact, not just a Clue artifact token. For example, you can sacrifice Wrench to pay for Alquist Proft, Master Sleuth's activated ability.")
        ruling("2024-02-02", "Some abilities trigger \"whenever you sacrifice a Clue\". Those abilities trigger whenever you sacrifice a Clue for any reason, not just to activate a Clue's activated ability.")
        ruling("2024-02-02", "Some spells and abilities that investigate may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Clue tokens.")
        ruling("2024-02-02", "You can't sacrifice a Clue to pay multiple costs. For example, you can't sacrifice a Clue token to activate its own ability and also to activate Alquist Proft, Master Sleuth's ability.")
        ruling("2024-02-02", "The artifacts retain any types, subtypes, supertypes, and abilities they have.")
        ruling("2024-02-02", "Clue is an artifact type. Even though it appears on some cards with other permanent types, it's never a creature type, a land type, or anything but an artifact type.")
    }
}
