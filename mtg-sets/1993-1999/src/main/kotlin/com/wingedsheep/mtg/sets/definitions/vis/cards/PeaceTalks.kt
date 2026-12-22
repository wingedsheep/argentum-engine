package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.TargetingKind
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PeaceTalks = card("Peace Talks") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "This turn and next turn, creatures can't attack, and players and permanents can't be the targets " +
        "of spells or activated abilities."

    spell {
        effect = Effects.CantAttackGroup(GroupFilter.AllCreatures, Duration.EndOfNextTurn) then
            Effects.ProhibitTargeting(
                TargetingKind.SPELLS,
                TargetingKind.ACTIVATED_ABILITIES,
                duration = Duration.EndOfNextTurn
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Roger Raupp"
        flavorText = "\"By the tongues of a thousand serpents, this time I do not lie.\"\n—Ahmahz il Kin, Suq'Ata diplomat"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21da279d-a723-4902-bf84-dfe2c569d4c8.jpg?1783947005"
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
        ruling("2006-02-01", "Doesn’t skip the Combat Phase, just renders creatures unable to attack.")
        ruling("2004-10-04", "Can be cast after your attack.")
        ruling("2004-10-04", "It affects the current turn and the next turn. This could affect the same player twice if they have two turns in a row, or it could affect different players. In a multiplayer game it affects exactly two turns, not a full round of turns.")
    }
}
