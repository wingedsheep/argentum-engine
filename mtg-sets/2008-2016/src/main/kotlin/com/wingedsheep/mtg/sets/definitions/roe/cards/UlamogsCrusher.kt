package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ulamog's Crusher
 * {8}
 * Creature — Eldrazi
 * 8/8
 *
 * Annihilator 2 (Whenever this creature attacks, defending player sacrifices two permanents of their
 * choice.)
 * This creature attacks each combat if able.
 *
 * Modeling notes:
 *  - Authored to `oracle-assay compile` (the Numeric ANNIHILATOR keyword ability + a [MustAttack]
 *    static). Annihilator is **display-only** in `rules-engine`, so — as Pathrazer of Ulamog and
 *    Artisan of Kozilek do — the keyword is declared for the printed line and lowered by hand into a
 *    `Triggers.self.attacks()` edict where the defending player sacrifices two permanents of their
 *    choice.
 */
val UlamogsCrusher = card("Ulamog's Crusher") {
    manaCost = "{8}"
    colorIdentity = ""
    typeLine = "Creature — Eldrazi"
    power = 8
    toughness = 8
    oracleText = "Annihilator 2 (Whenever this creature attacks, defending player sacrifices two permanents of their choice.)\n" +
        "This creature attacks each combat if able."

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

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "13"
        artist = "Todd Lockwood"
        flavorText = "\"Whatever the Eldrazi's purpose is, it has nothing to do with something so insignificant as us.\"\n—Nirthu, lone missionary"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76bacedb-9fa8-4a21-b0eb-e7ead64360b4.jpg?1783942011"
    }
}
