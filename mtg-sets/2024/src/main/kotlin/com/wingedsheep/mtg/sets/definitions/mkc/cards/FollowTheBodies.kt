package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FollowTheBodies = card("Follow the Bodies") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Gravestorm (When you cast this spell, copy it for each permanent put into a graveyard from the " +
        "battlefield this turn.)\n" +
        "Investigate. (Create a Clue token. It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copies = DynamicAmounts.permanentsPutIntoGraveyardFromBattlefieldThisTurn())
    }

    spell {
        effect = Effects.Investigate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Alfven Ato"
        flavorText = "\"The culprit doesn't seem to care about covering their tracks. Let's hope that's a good thing.\"\n—Morska"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52ecb9ef-37bc-4327-9ae6-bcef6e2fdb94.jpg?1783913048"
        ruling("2024-02-02", "The copies of Follow the Bodies created by its gravestorm ability are created on the stack, so they're not cast and won't cause abilities that trigger when a player casts a spell to trigger.")
        ruling("2024-02-02", "Gravestorm counts all permanents put into graveyards from the battlefield this turn. It doesn't matter who controlled those permanents, who owns them, or whether or not they were tokens.")
        ruling("2024-02-02", "You can't sacrifice a Clue to pay multiple costs. For example, you can't sacrifice a Clue token to activate its own ability and also to activate Alquist Proft, Master Sleuth's ability.")
        ruling("2024-02-02", "Some abilities trigger \"whenever you sacrifice a Clue\". Those abilities trigger whenever you sacrifice a Clue for any reason, not just to activate a Clue's activated ability.")
        ruling("2024-02-02", "Clue is an artifact type. Even though it appears on some cards with other permanent types, it's never a creature type, a land type, or anything but an artifact type.")
        ruling("2024-02-02", "Some spells and abilities that investigate may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Clue tokens.")
        ruling("2024-02-02", "If an effect refers to a Clue, it means any Clue artifact, not just a Clue artifact token. For example, you can sacrifice Wrench to pay for Alquist Proft, Master Sleuth's activated ability.")
        ruling("2024-02-02", "The triggered ability that creates the copies can itself be countered by anything that can counter a triggered ability. If it is countered, no copies will be put onto the stack.")
        ruling("2024-02-02", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with gravestorm won't affect the copies.")
    }
}
