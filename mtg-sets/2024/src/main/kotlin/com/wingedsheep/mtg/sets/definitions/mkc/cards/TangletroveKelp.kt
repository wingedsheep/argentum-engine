package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TangletroveKelp = card("Tangletrove Kelp") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Clue Plant"
    power = 6
    toughness = 6
    oracleText = "Ward {2}\n" +
        "At the beginning of each combat, other Clues you control become 6/6 Plant creatures in addition " +
        "to their other types until end of turn.\n" +
        "{2}, Sacrifice this creature: Draw a card."

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.withSubtype("Clue").youControl(), excludeSelf = true), Effects.BecomeCreature(EffectTarget.IterationEntity, 6, 6, creatureTypes = setOf("Plant")))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.SacrificeSelf)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Erikas Perl"
        flavorText = "Even experienced detectives can be strung along by planted evidence."
        imageUri = "https://cards.scryfall.io/normal/front/7/5/7582d7c0-6cb6-47d1-8026-3d661b5a809f.jpg?1783913046"
        ruling("2024-02-02", "Clues you control will keep any abilities they previously had while they’re creatures.")
        ruling("2024-02-02", "You can’t sacrifice a Clue to pay multiple costs. For example, you can’t sacrifice a Clue token to activate its own ability and also to activate Alquist Proft, Master Sleuth’s ability.")
        ruling("2024-02-02", "If a Clue you control is already a creature when Tangletrove Kelp’s second ability resolves, Tangletrove Kelp’s second ability will overwrite any previous effects that set that creature’s power and toughness to specific numbers. Effects that otherwise modify its power and toughness will still apply no matter when they took effect. The same is true for +1/+1 counters.")
        ruling("2024-02-02", "Some spells and abilities that investigate may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won’t resolve. You won’t create any Clue tokens.")
        ruling("2024-02-02", "Clue is an artifact type. Even though it appears on some cards with other permanent types, it’s never a creature type, a land type, or anything but an artifact type.")
        ruling("2024-02-02", "Some abilities trigger “whenever you sacrifice a Clue”. Those abilities trigger whenever you sacrifice a Clue for any reason, not just to activate a Clue’s activated ability.")
        ruling("2024-02-02", "If an effect refers to a Clue, it means any Clue artifact, not just a Clue artifact token. For example, you can sacrifice Wrench to pay for Alquist Proft, Master Sleuth’s activated ability.")
    }
}
