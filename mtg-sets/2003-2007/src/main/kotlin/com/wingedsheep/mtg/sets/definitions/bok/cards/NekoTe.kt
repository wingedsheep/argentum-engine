package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NekoTe = card("Neko-Te") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature deals damage to a creature, tap that creature. That creature doesn't untap during its controller's untap step for as long as this Equipment remains on the battlefield.\n" +
        "Whenever equipped creature deals damage to a player, that player loses 1 life.\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.attached.dealsDamage(Recipient.AnyCreature)
        effect = Effects.Tap(EffectTarget.TriggeringEntity) then Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP, EffectTarget.TriggeringEntity, Duration.WhileSourceOnBattlefield()
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsDamage(Recipient.AnyPlayer)
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "155"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13884a26-1e30-40d7-ae38-494154a5cf85.jpg?1783944177"
    }
}
