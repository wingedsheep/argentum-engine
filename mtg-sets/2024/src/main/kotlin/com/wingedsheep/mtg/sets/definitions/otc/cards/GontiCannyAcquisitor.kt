package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val GontiCannyAcquisitor = card("Gonti, Canny Acquisitor") {
    manaCost = "{2}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Aetherborn Rogue"
    power = 5
    toughness = 5
    oracleText = "Spells you cast but don't own cost {1} less to cast.\n" +
        "Whenever one or more creatures you control deal combat damage to a player, look at the top card " +
        "of that player's library, then exile it face down. You may play that card for as long as it " +
        "remains exiled, and mana of any type can be spent to cast that spell."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.youDontOwn()),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer, batch = true)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, player = Player.TriggeringPlayer))
            exile(top, Player.TriggeringPlayer, faceDown = FaceDownMode.HIDDEN)
            run(Effects.GrantMayPlayFromExile(top, MayPlayExpiry.Permanent, withAnyManaType = true))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Anna Podedworna"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03a7e79f-625a-49ac-9cb1-e1fe5f51f5a0.jpg?1783911972"
        ruling("2024-04-12", "Playing an exiled card causes it to leave exile. You can’t play it multiple times.")
        ruling("2024-04-12", "You may look at and play cards exiled face down with Gonti’s last ability (and spend mana of any type to do so) even if Gonti leaves the battlefield. If another player gains control of Gonti, that player can’t look at or play cards already exiled with Gonti, and you still can.")
        ruling("2024-04-12", "If you leave the game, any remaining face-down exiled cards remain exiled face down indefinitely. No player may look at them.")
        ruling("2024-04-12", "You pay all costs and follow all normal timing rules for cards played from exile with Gonti’s last ability. For example, if the exiled card is a land card, you may play it only during your main phase while the stack is empty.")
    }
}
