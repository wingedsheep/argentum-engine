package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * It That Betrays
 * {12}
 * Creature — Eldrazi
 * 11 / 11
 *
 * Annihilator 2 (Whenever this creature attacks, defending player sacrifices two permanents of
 * their choice.)
 * Whenever an opponent sacrifices a nontoken permanent, put that card onto the battlefield under
 * your control.
 *
 * Modeling notes:
 *  - Annihilator is display-only in the SDK, so it is lowered by hand exactly as on Pathrazer of
 *    Ulamog: a self-attacks trigger whose edict the defending player chooses.
 *  - The steal trigger is the per-permanent "an opponent sacrifices" scope
 *    (`Triggers.anOpponent.sacrifices`), which fires once for each matching permanent and binds it
 *    as the triggering entity. The nontoken test reads the sacrifice's last-known snapshot.
 *  - The return is not optional ("put", not "may") and reads the graveyard, whosever it is; a card
 *    that left the graveyard before resolution (exiled, or taken by another It That Betrays) does
 *    nothing, per the rulings. Any reason to sacrifice counts — costs and edicts alike.
 */
val ItThatBetrays = card("It That Betrays") {
    manaCost = "{12}"
    colorIdentity = ""
    typeLine = "Creature — Eldrazi"
    power = 11
    toughness = 11
    oracleText = "Annihilator 2 (Whenever this creature attacks, defending player sacrifices two permanents of their choice.)\n" +
        "Whenever an opponent sacrifices a nontoken permanent, put that card onto the battlefield under your control."

    keywordAbility(KeywordAbility.annihilator(2))

    // Annihilator 2 — the lowering of the display-only keyword ability above.
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Sacrifice(
            GameObjectFilter.Permanent,
            2,
            EffectTarget.PlayerRef(Player.DefendingPlayer)
        )
        description = "Annihilator 2"
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.sacrifices(GameObjectFilter.Any.nontoken())
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true)
        description = "Whenever an opponent sacrifices a nontoken permanent, put that card onto the " +
            "battlefield under your control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Tomasz Jedruszek"
        flavorText = "Your pleas for death shall go unheard."
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34d790ad-3559-4c32-9057-e2e326740bdc.jpg?1783942012"
        ruling("2010-06-15", "The second ability triggers whenever an opponent sacrifices a nontoken permanent for any reason, not just due to the annihilator ability.")
        ruling("2010-06-15", "It doesn't matter whose graveyard the permanent is put into, only that it was last controlled by, and sacrificed by, an opponent.")
        ruling("2010-06-15", "If an opponent sacrifices a nontoken permanent as part of paying the cost of a spell or ability, the second ability triggers and goes on the stack on top of it. This ability will resolve, causing you to return the card to the battlefield before the other spell or ability resolves.")
        ruling("2010-06-15", "When the second ability resolves, you must return the card to the battlefield, even if you don't want to.")
        ruling("2010-06-15", "If an opponent sacrifices an Aura, you'll choose what it enchants as you return it to the battlefield. No player can respond to the choice. Since an Aura doesn't target anything if it isn't cast as a spell, you can enchant a permanent with shroud this way.")
        ruling("2010-06-15", "If the sacrificed permanent that caused the second ability to trigger somehow leaves the graveyard before the ability resolves (possibly because it was returned to the battlefield by the ability of another It That Betrays), the ability simply won't do anything when it resolves.")
    }
}
