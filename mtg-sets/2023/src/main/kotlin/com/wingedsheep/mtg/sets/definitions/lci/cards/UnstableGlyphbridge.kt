package com.wingedsheep.mtg.sets.definitions.lci.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.craft
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Unstable Glyphbridge // Sandswirl Wanderglyph (CR 702.167, The Lost Caverns of Ixalan)
 * {3}{W}{W}
 * Artifact // Artifact Creature — Golem
 *
 * Front face — Unstable Glyphbridge ({3}{W}{W}, Artifact)
 *   When this artifact enters, if you cast it, for each player, choose a creature with power
 *   2 or less that player controls. Then destroy all creatures except creatures chosen this way.
 *   Craft with artifact {3}{W}{W}
 *
 * Back face — Sandswirl Wanderglyph (Artifact Creature — Golem, 5/3)
 *   Flying
 *   Whenever an opponent casts a spell during their turn, they can't attack you or
 *   planeswalkers you control this turn.
 *   Each opponent who attacked you or a planeswalker you control this turn can't cast spells.
 *
 * Implementation notes:
 *  - **ETB wipe** — the Winnowing shape: [ForEachPlayerEffect] (active player first) gathers each
 *    player's creatures, [Chooser.SourceController] lets the ability's controller pick the survivor
 *    (per the card's ruling, *you* choose for each player), with the selection filtered to power 2
 *    or less (evaluated against projected state). The unchosen remainder is destroyed via
 *    [MoveType.Destroy] inside the same iteration. A player with no power-≤2 creature gets no
 *    survivor (auto-selects nothing, everything is destroyed). Like Winnowing, the choose+destroy
 *    is interleaved per player rather than "all choices, then one simultaneous destruction" —
 *    identical outcomes except for exotic cross-player P/T dependencies mid-resolution and
 *    dies-trigger batching.
 *  - **"if you cast it"** — [Conditions.YouCastIt] as the trigger's intervening-if: false whenever
 *    the permanent was put onto the battlefield without being cast, which is exactly the craft
 *    return (and any reanimation/blink), so the wipe only fires on a cast.
 *  - **Craft with artifact {3}{W}{W}** — exact-count craft (`minCount = 1, maxCount = 1`) via the
 *    `craft(...)` helper; returns transformed as Sandswirl Wanderglyph.
 *  - **Back trigger** — "during their turn" is [Conditions.IsPlayersTurn] of the caster. The effect grants
 *    you a [CantAttackYou] over that player's creatures for the turn, so it also reaches a creature
 *    they get later that turn, and leaves them free to attack anyone else.
 *  - **Back static** — [PlayersCantCastSpells] over opponents, conditioned on
 *    [Conditions.PlayerAttackedPlayer] with [Player.Candidate], the player casting, as the attacker.
 */

private val UnstableGlyphbridgeFront = card("Unstable Glyphbridge") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "When this artifact enters, if you cast it, for each player, choose a creature " +
        "with power 2 or less that player controls. Then destroy all creatures except creatures " +
        "chosen this way.\n" +
        "Craft with artifact {3}{W}{W} ({3}{W}{W}, Exile this artifact, Exile another artifact " +
        "you control or an artifact card from your graveyard: Return this card transformed under " +
        "its owner's control. Craft only as a sorcery.)"

    // When this artifact enters, if you cast it, for each player, choose a creature with power
    // 2 or less that player controls. Then destroy all creatures except creatures chosen this way.
    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt()
        effect = Effects.ForEachPlayer(
            players = Player.ActivePlayerFirst,
            Effects.Pipeline {
                val playerCreatures = gather(
                    CardSource.ControlledPermanents(
                        player = Player.You,
                        filter = GameObjectFilter.Creature
                    )
                )
                // The ability's controller (not the iterated player) chooses; only creatures
                // with power 2 or less are selectable. No eligible creature -> nothing spared.
                val (_, doomed) = chooseExactlySplit(
                    1,
                    from = playerCreatures,
                    chooser = Chooser.SourceController,
                    filter = GameObjectFilter.Creature.powerAtMost(2),
                    prompt = "Choose a creature with power 2 or less this player controls",
                    useTargetingUI = true
                )
                destroy(doomed)
            }
        )
    }

    craft(GameObjectFilter.Artifact, "{3}{W}{W}", count = 1)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Bastien Grivet"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d70f48e7-582c-4dd2-a64e-6fd03fa6b77e.jpg?1782694578"
    }
}

private val SandswirlWanderglyph = card("Sandswirl Wanderglyph") {
    manaCost = ""
    colorIdentity = "W"
    typeLine = "Artifact Creature — Golem"
    power = 5
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever an opponent casts a spell during their turn, they can't attack you or " +
        "planeswalkers you control this turn.\n" +
        "Each opponent who attacked you or a planeswalker you control this turn can't cast spells."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        triggerRestriction = Conditions.IsPlayersTurn(Player.TriggeringPlayer)
        effect = Effects.GrantStaticAbility(
            ability = CantAttackYou(
                GroupFilter(GameObjectFilter.Creature.controlledByTriggeringPlayer()),
                coversPlaneswalkers = true
            ),
            target = EffectTarget.Controller
        )
    }

    // Each opponent who attacked you or a planeswalker you control this turn can't cast spells.
    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.EachOpponent,
            condition = Conditions.PlayerAttackedPlayer(
                attacker = Player.Candidate,
                defender = Player.You,
                orTheirPlaneswalker = true
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Bastien Grivet"
        imageUri = "https://cards.scryfall.io/normal/back/d/7/d70f48e7-582c-4dd2-a64e-6fd03fa6b77e.jpg?1782694578"
    }
}

val UnstableGlyphbridge: CardDefinition = CardDefinition.doubleFacedPermanent(
    frontFace = UnstableGlyphbridgeFront,
    backFace = SandswirlWanderglyph
)
